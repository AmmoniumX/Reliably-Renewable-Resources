package com.ammonium.resourcenodes.item;

import java.util.function.Consumer;

import com.ammonium.resourcenodes.ServerConfig;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Searches for nearby node deposits and marks them on the locator bar. The search runs on the
 * using player's client, so it costs the server nothing; the server only applies the cooldown.
 */
public class ScannerToolItem extends Item {
    private static final int TICKS_PER_SECOND = 20;

    /** Runs the search on the client. Set by the client entry point, does nothing on a dedicated server. */
    private static Consumer<Player> clientScanner = player -> {
    };

    public ScannerToolItem(Item.Properties properties) {
        super(properties);
    }

    public static void setClientScanner(Consumer<Player> scanner) {
        clientScanner = scanner;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int cooldown = ServerConfig.SCANNER_COOLDOWN.get() * TICKS_PER_SECOND;
        if (cooldown > 0) {
            // Applied on both sides so the client cannot scan again before the server's cooldown arrives.
            player.getCooldowns().addCooldown(stack, cooldown);
        }
        if (level.isClientSide()) {
            clientScanner.accept(player);
        }
        return InteractionResult.SUCCESS;
    }
}
