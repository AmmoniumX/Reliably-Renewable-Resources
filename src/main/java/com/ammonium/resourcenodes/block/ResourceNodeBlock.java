package com.ammonium.resourcenodes.block;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.ammonium.resourcenodes.ServerConfig;
import com.ammonium.resourcenodes.advancement.NodeAdvancements;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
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
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;

/**
 * An ore node of a given {@link NodeType}, see {@link NodeState} for its states.
 * <p>
 * Inactive and full nodes are mined like any block of their type's {@link NodeType#hardness()}.
 * <p>
 * An {@link NodeState#INACTIVE inactive} node (placed by world generation) behaves like an ore: it
 * drops the same loot as a full node and is removed when broken.
 * <p>
 * An activated node never disappears from the world. Mining a {@link NodeState#FULL full} node
 * drops its loot table and leaves the block in place as {@link NodeState#EMPTIED emptied}. An
 * emptied node is unbreakable for survival players, explosions, mobs and pistons, like bedrock,
 * and has a chance ({@link #REFILL_CHANCE}) to refill on each random tick. Creative players can
 * still remove any node entirely.
 * <p>
 * Shift right-clicking a full node turns it back into an inactive one (see {@link #tryDeactivate}).
 * <p>
 * Everything a node drops is multiplied by the server's {@link ServerConfig#NODE_DROP_MULTIPLIER}.
 * <p>
 * A node placed by a player starts out full. While being mined (unless emptied), it gives off dust
 * particles in its type's color, like redstone ore.
 */
public class ResourceNodeBlock extends Block {
    public static final MapCodec<ResourceNodeBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            NodeType.CODEC.fieldOf("node_type").forGetter(ResourceNodeBlock::getNodeType),
            propertiesCodec()
    ).apply(i, ResourceNodeBlock::new));
    public static final EnumProperty<NodeState> NODE_STATE = EnumProperty.create("node_state", NodeState.class);

    /** Same explosion resistance as bedrock. */
    private static final float EMPTIED_EXPLOSION_RESISTANCE = 3_600_000.0F;

    /** Chance that an emptied node refills on each of its random ticks. */
    private static final float REFILL_CHANCE = 1.0F / 3.0F;
    /** How many dust particles appear on each uncovered face of a node when it is activated or deactivated. */
    private static final int ACTIVATION_PARTICLES_PER_FACE = 6;

    private final NodeType nodeType;

    public ResourceNodeBlock(NodeType nodeType, BlockBehaviour.Properties properties) {
        super(properties);
        this.nodeType = nodeType;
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

    public NodeType getNodeType() {
        return this.nodeType;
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
        if (isEmptied(state) && random.nextFloat() < REFILL_CHANCE) {
            level.setBlock(pos, state.setValue(NODE_STATE, NodeState.FULL), Block.UPDATE_ALL);
        }
    }

    /** Shift right-clicking with an empty hand deactivates the node. Holding an item, the item handles it instead. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        return player.isSecondaryUseActive() ? tryDeactivate(state, level, pos, player) : InteractionResult.PASS;
    }

    /**
     * Turns a full node back into an inactive one. Emptied nodes cannot be deactivated: an inactive
     * node drops full loot when mined, so deactivating an emptied node would refill it instantly.
     * Returns {@link InteractionResult#PASS} for inactive nodes, which have nothing to deactivate.
     */
    public static InteractionResult tryDeactivate(BlockState state, Level level, BlockPos pos, Player player) {
        switch (getNodeState(state)) {
            case INACTIVE -> {
                return InteractionResult.PASS;
            }
            case EMPTIED -> {
                if (!level.isClientSide()) {
                    player.sendOverlayMessage(Component.translatable("message.reliablyrenewable.node.cannot_deactivate_emptied"));
                }
                return InteractionResult.FAIL;
            }
            case FULL -> {
                setActivation(state, level, pos, player, NodeState.INACTIVE, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), "message.reliablyrenewable.node.deactivated");
                return InteractionResult.SUCCESS;
            }
        }
        throw new IllegalStateException("Unknown node state " + getNodeState(state));
    }

    /**
     * Turns an inactive node into a full one. Returns {@link InteractionResult#PASS} for nodes that
     * are already active.
     */
    public static InteractionResult tryActivate(BlockState state, Level level, BlockPos pos, @Nullable Player player) {
        if (isActive(state)) {
            return InteractionResult.PASS;
        }
        setActivation(state, level, pos, player, NodeState.FULL, SoundEvents.RESPAWN_ANCHOR_CHARGE, "message.reliablyrenewable.node.activated");
        return InteractionResult.SUCCESS;
    }

    /**
     * Sets an activated or deactivated node's new state, with a sound, a burst of the node's dust
     * particles (see {@link NodeParticles}) and an action bar message to the player.
     */
    private static void setActivation(BlockState state, Level level, BlockPos pos, @Nullable Player player, NodeState newState,
            SoundEvent sound, String messageKey) {
        BlockState changed = state.setValue(NODE_STATE, newState);
        level.setBlock(pos, changed, Block.UPDATE_ALL_IMMEDIATE);
        level.playSound(player, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, changed));
        if (level instanceof ServerLevel serverLevel) {
            DustParticleOptions dust = NodeParticles.dust(((ResourceNodeBlock) state.getBlock()).getNodeType());
            NodeParticles.forEachFacePoint(level, pos, level.getRandom(), ACTIVATION_PARTICLES_PER_FACE,
                    point -> serverLevel.sendParticles(dust, point.x, point.y, point.z, 1, 0.0, 0.0, 0.0, 0.0));
            if (player != null) {
                player.sendOverlayMessage(Component.translatable(messageKey, state.getBlock().getName()));
            }
        }
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return multiplyDrops(super.getDrops(state, params), ServerConfig.NODE_DROP_MULTIPLIER.get(), params.getLevel().getRandom());
    }

    /**
     * Multiplies the count of every drop. The fractional part of each new count becomes one more
     * item with that chance, and counts above an item's stack size are split into several stacks.
     */
    private static List<ItemStack> multiplyDrops(List<ItemStack> drops, double multiplier, RandomSource random) {
        if (multiplier == 1.0) {
            return drops;
        }
        List<ItemStack> multiplied = new ArrayList<>();
        for (ItemStack drop : drops) {
            double exactCount = drop.getCount() * multiplier;
            int count = (int) exactCount;
            if (random.nextDouble() < exactCount - count) {
                count++;
            }
            while (count > 0) {
                int stackSize = Math.min(count, drop.getMaxStackSize());
                multiplied.add(drop.copyWithCount(stackSize));
                count -= stackSize;
            }
        }
        return multiplied;
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return isEmptied(state) ? 0.0F : super.getDestroyProgress(state, player, level, pos);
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
            case INACTIVE -> {
                boolean destroyed = super.onDestroyedByPlayer(state, level, pos, player, toolStack, willHarvest, fluid);
                if (destroyed && player instanceof ServerPlayer serverPlayer) {
                    NodeAdvancements.BREAK_INACTIVE_NODE.get().trigger(serverPlayer);
                }
                yield destroyed;
            }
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
