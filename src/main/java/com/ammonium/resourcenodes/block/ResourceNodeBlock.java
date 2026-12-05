package com.ammonium.resourcenodes.block;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.PushReaction;

/**
 * An ore node, see {@link NodeState} for its states.
 * <p>
 * An {@link NodeState#INACTIVE inactive} node (placed by world generation) behaves like a tougher
 * ore: it takes twice as long to mine, drops extra loot and is removed when broken.
 * <p>
 * An activated node never disappears from the world. Mining a {@link NodeState#FULL full} node
 * drops its loot table and leaves the block in place as {@link NodeState#EMPTIED emptied}. An
 * emptied node is unbreakable for survival players, explosions, mobs and pistons, like bedrock,
 * and refills on its next random tick. Creative players can still remove any node entirely.
 * <p>
 * A node placed by a player starts out full. While being mined (unless emptied), it gives off dust
 * particles in its {@link #getParticleColor() particle color}, like redstone ore.
 */
public class ResourceNodeBlock extends Block {
    public static final MapCodec<ResourceNodeBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.INT.fieldOf("particle_color").forGetter(ResourceNodeBlock::getParticleColor),
            propertiesCodec()
    ).apply(i, ResourceNodeBlock::new));
    public static final EnumProperty<NodeState> NODE_STATE = EnumProperty.create("node_state", NodeState.class);

    /** Same explosion resistance as bedrock. */
    private static final float EMPTIED_EXPLOSION_RESISTANCE = 3_600_000.0F;
    /** Inactive nodes take this many times longer to mine than full ones. */
    private static final float INACTIVE_BREAK_TIME_MULTIPLIER = 4.0F;

    /** RGB color of the dust particles given off while the node is being mined. */
    private final int particleColor;

    public ResourceNodeBlock(int particleColor, BlockBehaviour.Properties properties) {
        super(properties);
        this.particleColor = particleColor;
        this.registerDefaultState(this.stateDefinition.any().setValue(NODE_STATE, NodeState.FULL));
    }

    @Override
    public MapCodec<ResourceNodeBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NODE_STATE);
    }

    public int getParticleColor() {
        return this.particleColor;
    }

    public static NodeState getNodeState(BlockState state) {
        return state.getValue(NODE_STATE);
    }

    public static boolean isActive(BlockState state) {
        return getNodeState(state) != NodeState.INACTIVE;
    }

    public static boolean isEmptied(BlockState state) {
        return getNodeState(state) == NodeState.EMPTIED;
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return isEmptied(state);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (isEmptied(state)) {
            level.setBlock(pos, state.setValue(NODE_STATE, NodeState.FULL), Block.UPDATE_ALL);
        }
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return switch (getNodeState(state)) {
            case INACTIVE -> super.getDestroyProgress(state, player, level, pos) / INACTIVE_BREAK_TIME_MULTIPLIER;
            case FULL -> super.getDestroyProgress(state, player, level, pos);
            case EMPTIED -> 0.0F;
        };
    }

    /**
     * Inactive nodes are removed like regular blocks. A full node is replaced with its emptied
     * state instead; returning true lets the server continue with {@link #playerDestroy}, which
     * drops the loot for the full state.
     */
    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, ItemStack toolStack, boolean willHarvest, FluidState fluid) {
        if (player.isCreative()) {
            return super.onDestroyedByPlayer(state, level, pos, player, toolStack, willHarvest, fluid);
        }
        return switch (getNodeState(state)) {
            case INACTIVE -> super.onDestroyedByPlayer(state, level, pos, player, toolStack, willHarvest, fluid);
            case FULL -> level.setBlock(pos, state.setValue(NODE_STATE, NodeState.EMPTIED), Block.UPDATE_ALL_IMMEDIATE);
            case EMPTIED -> false;
        };
    }

    @Override
    public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
        return isEmptied(state) ? EMPTIED_EXPLOSION_RESISTANCE : super.getExplosionResistance(state, level, pos, explosion);
    }

    /** A full node caught in an explosion still drops its loot, but is left behind emptied. */
    @Override
    public void onBlockExploded(BlockState state, ServerLevel level, BlockPos pos, Explosion explosion) {
        switch (getNodeState(state)) {
            case INACTIVE -> super.onBlockExploded(state, level, pos, explosion);
            case FULL -> {
                level.setBlock(pos, state.setValue(NODE_STATE, NodeState.EMPTIED), Block.UPDATE_ALL);
                this.wasExploded(level, pos, explosion);
            }
            case EMPTIED -> {
            }
        }
    }

    /** Mobs such as the wither or ender dragon would remove an active node outright, so they cannot break one. */
    @Override
    public boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
        return !isActive(state) && super.canEntityDestroy(state, level, pos, entity);
    }

    /** Active nodes are fixed in place. Inactive nodes use the block's configured push reaction. */
    @Override
    public @Nullable PushReaction getPistonPushReaction(BlockState state) {
        return isActive(state) ? PushReaction.BLOCK : null;
    }
}
