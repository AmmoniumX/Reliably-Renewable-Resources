package com.ammonium.resourcenodes.item;

import com.ammonium.resourcenodes.block.ResourceNodeBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Turns an inactive {@link ResourceNodeBlock} into a full, renewable node when used on it. Used
 * while sneaking, it turns a full node back into an inactive one instead.
 */
public class NodeActivatorItem extends Item {
    public NodeActivatorItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof ResourceNodeBlock)) {
            return InteractionResult.PASS;
        }
        Player player = context.getPlayer();
        if (ResourceNodeBlock.isActive(state)) {
            return player != null && player.isSecondaryUseActive()
                    ? ResourceNodeBlock.tryDeactivate(state, level, pos, player)
                    : InteractionResult.PASS;
        }
        return ResourceNodeBlock.tryActivate(state, level, pos, player);
    }
}
