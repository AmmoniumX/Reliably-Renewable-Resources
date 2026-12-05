package com.ammonium.resourcenodes.block;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.PushReaction;

/**
 * An ore node that never disappears from the world. Mining a full node drops its loot table
 * (like a regular ore) and leaves the block in place with {@link #EMPTIED} set. An emptied node
 * is unbreakable for survival players, explosions, mobs and pistons, like bedrock.
 * An emptied node refills on its next random tick. Creative players can still remove a node entirely.
 */
public class ResourceNodeBlock extends Block {
    public static final MapCodec<ResourceNodeBlock> CODEC = simpleCodec(ResourceNodeBlock::new);
    public static final BooleanProperty EMPTIED = BooleanProperty.create("emptied");

    /** Same explosion resistance as bedrock. */
    private static final float EMPTIED_EXPLOSION_RESISTANCE = 3_600_000.0F;

    public ResourceNodeBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(EMPTIED, false));
    }

    @Override
    public MapCodec<ResourceNodeBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(EMPTIED);
    }

    public static boolean isEmptied(BlockState state) {
        return state.getValue(EMPTIED);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return isEmptied(state);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (isEmptied(state)) {
            level.setBlock(pos, state.setValue(EMPTIED, false), Block.UPDATE_ALL);
        }
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return isEmptied(state) ? 0.0F : super.getDestroyProgress(state, player, level, pos);
    }

    /**
     * Replaces the node with its emptied state instead of removing it. Returning true lets the
     * server continue with {@link #playerDestroy}, which drops the loot for the full state.
     */
    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, ItemStack toolStack, boolean willHarvest, FluidState fluid) {
        if (player.isCreative()) {
            return super.onDestroyedByPlayer(state, level, pos, player, toolStack, willHarvest, fluid);
        }
        if (isEmptied(state)) {
            return false;
        }
        return level.setBlock(pos, state.setValue(EMPTIED, true), Block.UPDATE_ALL_IMMEDIATE);
    }

    @Override
    public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
        return isEmptied(state) ? EMPTIED_EXPLOSION_RESISTANCE : super.getExplosionResistance(state, level, pos, explosion);
    }

    /** A full node caught in an explosion still drops its loot, but is left behind emptied. */
    @Override
    public void onBlockExploded(BlockState state, ServerLevel level, BlockPos pos, Explosion explosion) {
        if (isEmptied(state)) {
            return;
        }
        level.setBlock(pos, state.setValue(EMPTIED, true), Block.UPDATE_ALL);
        this.wasExploded(level, pos, explosion);
    }

    /** Mobs such as the wither or ender dragon would remove the node outright, so they cannot break it. */
    @Override
    public boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
        return false;
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.BLOCK;
    }
}
