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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * A stone boulder on the surface with inactive nodes of one type set into its exposed top.
 * <p>
 * The boulder always has the same shape: an ellipsoid {@value #WIDTH_RADIUS} blocks out from its
 * center horizontally and {@value #HEIGHT_RADIUS} vertically (about 10 wide). Its center sits on
 * the ground block, so the lower half is buried and a dome about 4 blocks tall shows above ground.
 * It is mostly stone, mixed with some cobblestone and andesite. Nodes, always the stone variant,
 * replace randomly chosen outer blocks of the visible half.
 * <p>
 * The boulder only replaces air, plants, snow and natural terrain (dirt, sand, gravel and stone),
 * and is not generated on or in water or lava.
 */
public class NodeBoulderFeature extends Feature<NodeDepositConfiguration> {
    private static final double WIDTH_RADIUS = 5.0;
    private static final double HEIGHT_RADIUS = 4.0;
    private static final float COBBLESTONE_CHANCE = 0.15F;
    private static final float ANDESITE_CHANCE = 0.10F;

    private static final List<BlockPos> BODY = createBody();
    /** Outer blocks of the boulder at or above its center, where nodes can go. */
    private static final List<BlockPos> VISIBLE_SURFACE = createVisibleSurface(BODY);

    public NodeBoulderFeature() {
        super(NodeDepositConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NodeDepositConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();

        BlockPos pos = context.origin();
        int lowestCenter = level.getMinY() + (int) Math.ceil(HEIGHT_RADIUS);
        while (pos.getY() > lowestCenter && isAboveGround(level.getBlockState(pos.below()))) {
            pos = pos.below();
        }
        BlockPos center = pos.below();
        if (!isTerrain(level.getBlockState(center))) {
            return false;
        }
        for (BlockPos offset : BODY) {
            if (!level.getBlockState(center.offset(offset)).getFluidState().isEmpty()) {
                return false;
            }
        }

        for (BlockPos offset : BODY) {
            BlockPos blockPos = center.offset(offset);
            if (canReplace(level.getBlockState(blockPos))) {
                level.setBlock(blockPos, bodyBlock(random), Block.UPDATE_CLIENTS);
            }
        }

        List<BlockPos> nodeSpots = new ArrayList<>(VISIBLE_SURFACE);
        Util.shuffle(nodeSpots, random);
        int nodeCount = Math.min(context.config().nodeCount().sample(random), nodeSpots.size());
        BlockState node = ResourceNodes.nodes().get(context.config().nodeType(), NodeVariant.STONE).get().defaultBlockState()
                .setValue(ResourceNodeBlock.NODE_STATE, NodeState.INACTIVE);
        for (BlockPos offset : nodeSpots.subList(0, nodeCount)) {
            BlockPos blockPos = center.offset(offset);
            if (isBoulderBlock(level.getBlockState(blockPos))) {
                level.setBlock(blockPos, node, Block.UPDATE_CLIENTS);
            }
        }
        return true;
    }

    /** True for blocks the boulder can settle through on its way down to the ground. */
    private static boolean isAboveGround(BlockState state) {
        return state.getFluidState().isEmpty() && (state.isAir() || state.canBeReplaced());
    }

    private static boolean isTerrain(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(BlockTags.SAND) || state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(Blocks.GRAVEL) || state.is(BlockTags.SNOW);
    }

    private static boolean canReplace(BlockState state) {
        return !state.is(BlockTags.FEATURES_CANNOT_REPLACE) && (isAboveGround(state) || isTerrain(state));
    }

    private static boolean isBoulderBlock(BlockState state) {
        return state.is(Blocks.STONE) || state.is(Blocks.COBBLESTONE) || state.is(Blocks.ANDESITE);
    }

    private static BlockState bodyBlock(RandomSource random) {
        float roll = random.nextFloat();
        if (roll < COBBLESTONE_CHANCE) {
            return Blocks.COBBLESTONE.defaultBlockState();
        }
        if (roll < COBBLESTONE_CHANCE + ANDESITE_CHANCE) {
            return Blocks.ANDESITE.defaultBlockState();
        }
        return Blocks.STONE.defaultBlockState();
    }

    private static List<BlockPos> createBody() {
        List<BlockPos> body = new ArrayList<>();
        int width = (int) Math.ceil(WIDTH_RADIUS);
        int height = (int) Math.ceil(HEIGHT_RADIUS);
        for (int x = -width; x <= width; x++) {
            for (int y = -height; y <= height; y++) {
                for (int z = -width; z <= width; z++) {
                    double dx = x / WIDTH_RADIUS;
                    double dy = y / HEIGHT_RADIUS;
                    double dz = z / WIDTH_RADIUS;
                    if (dx * dx + dy * dy + dz * dz <= 1.0) {
                        body.add(new BlockPos(x, y, z));
                    }
                }
            }
        }
        return List.copyOf(body);
    }

    private static List<BlockPos> createVisibleSurface(List<BlockPos> body) {
        Set<BlockPos> inside = new HashSet<>(body);
        List<BlockPos> surface = new ArrayList<>();
        for (BlockPos pos : body) {
            if (pos.getY() < 0) {
                continue;
            }
            for (Direction direction : Direction.values()) {
                if (!inside.contains(pos.relative(direction))) {
                    surface.add(pos);
                    break;
                }
            }
        }
        return List.copyOf(surface);
    }
}
