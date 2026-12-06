package com.ammonium.resourcenodes.client;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import com.ammonium.resourcenodes.ServerConfig;
import com.ammonium.resourcenodes.block.NodeType;
import com.ammonium.resourcenodes.block.ResourceNodeBlock;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/**
 * Finds node deposits around the player in the chunks their client has loaded, and marks each
 * one on the locator bar.
 * <p>
 * Chunk sections whose palette has no node block are skipped without looking at their blocks,
 * so only the few sections that actually contain nodes are scanned block by block. Nodes of the
 * same type within {@value #DEPOSIT_JOIN_DISTANCE} blocks of each other form one deposit.
 */
public final class DepositScanner {
    private static final int DEPOSIT_JOIN_DISTANCE = 10;
    private static final int TICKS_PER_SECOND = 20;
    private static final Predicate<BlockState> IS_NODE = state -> state.getBlock() instanceof ResourceNodeBlock;

    private DepositScanner() {
    }

    /** A group of nearby nodes of one type, located at the average position of its nodes. */
    public record Deposit(NodeType type, BlockPos center) {
    }

    public static void scanAndMark(Player player) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null) {
            return;
        }
        int radius = ServerConfig.SCANNER_RADIUS.get();
        List<Deposit> deposits = findDeposits(level, player.blockPosition(), radius);
        int duration = ServerConfig.SCANNER_MARKER_DURATION.get() * TICKS_PER_SECOND;
        for (Deposit deposit : deposits) {
            DepositMarkers.mark(deposit, duration);
        }
        String key = deposits.size() == 1 ? "message.reliablyrenewable.scanner_tool.found_one" : "message.reliablyrenewable.scanner_tool.found";
        minecraft.gui.setOverlayMessage(Component.translatable(key, deposits.size(), radius), false);
    }

    public static List<Deposit> findDeposits(ClientLevel level, BlockPos center, int radius) {
        Map<NodeType, List<BlockPos>> nodesByType = new LinkedHashMap<>();
        long radiusSquared = (long) radius * radius;
        int minSectionY = SectionPos.blockToSectionCoord(center.getY() - radius);
        int maxSectionY = SectionPos.blockToSectionCoord(center.getY() + radius);

        for (int chunkX = SectionPos.blockToSectionCoord(center.getX() - radius); chunkX <= SectionPos.blockToSectionCoord(center.getX() + radius); chunkX++) {
            for (int chunkZ = SectionPos.blockToSectionCoord(center.getZ() - radius); chunkZ <= SectionPos.blockToSectionCoord(center.getZ() + radius); chunkZ++) {
                LevelChunk chunk = level.getChunkSource().getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
                if (chunk == null) {
                    continue;
                }
                LevelChunkSection[] sections = chunk.getSections();
                for (int index = 0; index < sections.length; index++) {
                    int sectionY = chunk.getSectionYFromSectionIndex(index);
                    LevelChunkSection section = sections[index];
                    if (sectionY < minSectionY || sectionY > maxSectionY || section.hasOnlyAir() || !section.maybeHas(IS_NODE)) {
                        continue;
                    }
                    collectNodes(section, SectionPos.of(chunkX, sectionY, chunkZ), center, radiusSquared, nodesByType);
                }
            }
        }

        List<Deposit> deposits = new ArrayList<>();
        nodesByType.forEach((type, nodes) -> groupIntoDeposits(type, nodes, deposits));
        return deposits;
    }

    private static void collectNodes(LevelChunkSection section, SectionPos sectionPos, BlockPos center, long radiusSquared, Map<NodeType, List<BlockPos>> nodesByType) {
        for (int y = 0; y < SectionPos.SECTION_SIZE; y++) {
            for (int z = 0; z < SectionPos.SECTION_SIZE; z++) {
                for (int x = 0; x < SectionPos.SECTION_SIZE; x++) {
                    if (section.getBlockState(x, y, z).getBlock() instanceof ResourceNodeBlock node) {
                        BlockPos pos = sectionPos.origin().offset(x, y, z);
                        if (pos.distSqr(center) <= radiusSquared) {
                            nodesByType.computeIfAbsent(node.getNodeType(), t -> new ArrayList<>()).add(pos);
                        }
                    }
                }
            }
        }
    }

    /** Joins nodes that are within {@link #DEPOSIT_JOIN_DISTANCE} of each other, directly or through other nodes. */
    private static void groupIntoDeposits(NodeType type, List<BlockPos> nodes, List<Deposit> deposits) {
        int joinDistanceSquared = DEPOSIT_JOIN_DISTANCE * DEPOSIT_JOIN_DISTANCE;
        int[] parent = new int[nodes.size()];
        for (int i = 0; i < parent.length; i++) {
            parent[i] = i;
        }
        for (int i = 0; i < nodes.size(); i++) {
            for (int j = i + 1; j < nodes.size(); j++) {
                if (nodes.get(i).distSqr(nodes.get(j)) <= joinDistanceSquared) {
                    parent[root(parent, i)] = root(parent, j);
                }
            }
        }

        Map<Integer, List<BlockPos>> groups = new HashMap<>();
        for (int i = 0; i < nodes.size(); i++) {
            groups.computeIfAbsent(root(parent, i), r -> new ArrayList<>()).add(nodes.get(i));
        }
        for (List<BlockPos> group : groups.values()) {
            long x = 0;
            long y = 0;
            long z = 0;
            for (BlockPos pos : group) {
                x += pos.getX();
                y += pos.getY();
                z += pos.getZ();
            }
            int size = group.size();
            deposits.add(new Deposit(type, new BlockPos(Math.round((float) x / size), Math.round((float) y / size), Math.round((float) z / size))));
        }
    }

    private static int root(int[] parent, int i) {
        while (parent[i] != i) {
            parent[i] = parent[parent[i]];
            i = parent[i];
        }
        return i;
    }
}
