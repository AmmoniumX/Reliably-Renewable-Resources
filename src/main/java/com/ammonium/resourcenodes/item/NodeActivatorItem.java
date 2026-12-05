package com.ammonium.resourcenodes.item;

import com.ammonium.resourcenodes.block.NodeState;
import com.ammonium.resourcenodes.block.ResourceNodeBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/** Turns an inactive {@link ResourceNodeBlock} into a full, renewable node when used on it. */
public class NodeActivatorItem extends Item {
    public NodeActivatorItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof ResourceNodeBlock) || ResourceNodeBlock.isActive(state)) {
            return InteractionResult.PASS;
        }

        Player player = context.getPlayer();
        BlockState activated = state.setValue(ResourceNodeBlock.NODE_STATE, NodeState.FULL);
        level.setBlock(pos, activated, Block.UPDATE_ALL_IMMEDIATE);
        level.playSound(player, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, activated));
        return InteractionResult.SUCCESS;
    }
}
