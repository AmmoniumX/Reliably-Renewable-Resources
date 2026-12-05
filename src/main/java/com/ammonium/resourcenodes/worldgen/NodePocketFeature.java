package com.ammonium.resourcenodes.worldgen;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.ammonium.resourcenodes.ResourceNodes;
import com.ammonium.resourcenodes.block.NodeState;
import com.ammonium.resourcenodes.block.NodeVariant;
import com.ammonium.resourcenodes.block.ResourceNodeBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * A cluster of inactive nodes of one type, scattered over the shell of a fixed ellipsoid.
 * <p>
 * The ellipsoid's interior reaches {@value #INTERIOR_WIDTH_RADIUS} blocks out from the center
 * horizontally and {@value #INTERIOR_HEIGHT_RADIUS} vertically (5 wide, 3 tall), and its shell is
 * every block that touches the interior on a face. Nodes replace randomly chosen shell blocks, in
 * the stone or deepslate variant matching the rock they replace. The interior, and every shell
 * block that does not become a node, is left as it was.
 * <p>
 * Only stone and deepslate ore-replaceable blocks are ever changed. The pocket is not generated if
 * less than half of its shell is rock (for example when it would sit in the middle of a large cave).
 */
public class NodePocketFeature extends Feature<NodePocketConfiguration> {
    private static final double INTERIOR_WIDTH_RADIUS = 2.0;
    private static final double INTERIOR_HEIGHT_RADIUS = 1.5;
    private static final float MIN_SOLID_SHELL_FRACTION = 0.5F;

    private static final List<BlockPos> INTERIOR = createInterior();
    private static final List<BlockPos> SHELL = createShell(INTERIOR);
    /** The most nodes a pocket can hold: one per shell block. */
    public static final int MAX_NODES = SHELL.size();

    public NodePocketFeature() {
        super(NodePocketConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NodePocketConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        List<BlockPos> rockShell = new ArrayList<>();
        for (BlockPos offset : SHELL) {
            BlockPos pos = origin.offset(offset);
            if (isRock(level.getBlockState(pos))) {
                rockShell.add(pos);
            }
        }
        if (rockShell.size() < SHELL.size() * MIN_SOLID_SHELL_FRACTION) {
            return false;
        }
        Util.shuffle(rockShell, random);
        int nodeCount = Math.min(context.config().nodeCount().sample(random), rockShell.size());
        for (BlockPos pos : rockShell.subList(0, nodeCount)) {
            NodeVariant variant = level.getBlockState(pos).is(BlockTags.DEEPSLATE_ORE_REPLACEABLES) ? NodeVariant.DEEPSLATE : NodeVariant.STONE;
            BlockState node = ResourceNodes.NODES.get(context.config().nodeType(), variant).get().defaultBlockState()
                    .setValue(ResourceNodeBlock.NODE_STATE, NodeState.INACTIVE);
            level.setBlock(pos, node, Block.UPDATE_CLIENTS);
        }
        return true;
    }

    private static boolean isRock(BlockState state) {
        return state.is(BlockTags.STONE_ORE_REPLACEABLES) || state.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
    }

    private static List<BlockPos> createInterior() {
        List<BlockPos> interior = new ArrayList<>();
        int width = (int) Math.ceil(INTERIOR_WIDTH_RADIUS);
        int height = (int) Math.ceil(INTERIOR_HEIGHT_RADIUS);
        for (int x = -width; x <= width; x++) {
            for (int y = -height; y <= height; y++) {
                for (int z = -width; z <= width; z++) {
                    double dx = x / INTERIOR_WIDTH_RADIUS;
                    double dy = y / INTERIOR_HEIGHT_RADIUS;
                    double dz = z / INTERIOR_WIDTH_RADIUS;
                    if (dx * dx + dy * dy + dz * dz <= 1.0) {
                        interior.add(new BlockPos(x, y, z));
                    }
                }
            }
        }
        return List.copyOf(interior);
    }

    private static List<BlockPos> createShell(List<BlockPos> interior) {
        Set<BlockPos> inside = new HashSet<>(interior);
        Set<BlockPos> shell = new HashSet<>();
        for (BlockPos pos : interior) {
            for (Direction direction : Direction.values()) {
                BlockPos neighbor = pos.relative(direction);
                if (!inside.contains(neighbor)) {
                    shell.add(neighbor);
                }
            }
        }
        // Sorted so the order, and therefore generation with a given seed, never changes.
        return shell.stream().sorted().toList();
    }
}
