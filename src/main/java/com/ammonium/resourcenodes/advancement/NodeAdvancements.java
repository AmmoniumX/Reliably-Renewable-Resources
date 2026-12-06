package com.ammonium.resourcenodes.advancement;

import com.ammonium.resourcenodes.ResourceNodes;
import com.ammonium.resourcenodes.block.ResourceNodeBlock;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.PlayerTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The mod's advancement triggers, and the server-side checks that fire them.
 * <p>
 * {@code reliablyrenewable:look_at_node} fires when a player aims at a node within reach. The game
 * has no event for what a player is looking at, so every {@value #LOOK_CHECK_INTERVAL} ticks the
 * server traces the player's view, for players who don't have the
 * {@code reliablyrenewable:look_at_node} advancement yet.
 */
@EventBusSubscriber(modid = ResourceNodes.MODID)
public final class NodeAdvancements {
    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS = DeferredRegister.create(Registries.TRIGGER_TYPE, ResourceNodes.MODID);

    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> LOOK_AT_NODE = TRIGGERS.register("look_at_node", PlayerTrigger::new);
    /** Fired by {@link com.ammonium.resourcenodes.block.ResourceNodeBlock} when a survival player breaks an inactive node. */
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> BREAK_INACTIVE_NODE = TRIGGERS.register("break_inactive_node", PlayerTrigger::new);

    private static final Identifier LOOK_AT_NODE_ADVANCEMENT = Identifier.fromNamespaceAndPath(ResourceNodes.MODID, "look_at_node");
    /** How often, in ticks, to check what a player is looking at. */
    private static final int LOOK_CHECK_INTERVAL = 10;

    private NodeAdvancements() {
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % LOOK_CHECK_INTERVAL != 0) {
            return;
        }
        AdvancementHolder advancement = player.level().getServer().getAdvancements().get(LOOK_AT_NODE_ADVANCEMENT);
        if (advancement == null || player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            return;
        }
        HitResult hit = player.pick(player.blockInteractionRange(), 1.0F, false);
        if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK
                && player.level().getBlockState(blockHit.getBlockPos()).getBlock() instanceof ResourceNodeBlock) {
            LOOK_AT_NODE.get().trigger(player);
        }
    }
}
