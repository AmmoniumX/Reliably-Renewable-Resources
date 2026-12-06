package com.ammonium.resourcenodes;

import java.util.List;

import com.ammonium.resourcenodes.block.NodeType;
import com.ammonium.resourcenodes.client.DepositMarkers;
import com.ammonium.resourcenodes.client.DepositScanner;
import com.ammonium.resourcenodes.client.DepositWaypointLayer;
import com.ammonium.resourcenodes.client.ResourceNodeClientExtensions;
import com.ammonium.resourcenodes.item.ScannerToolItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.registries.DeferredBlock;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = ResourceNodes.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = ResourceNodes.MODID, value = Dist.CLIENT)
public class ResourceNodesClient {
    public ResourceNodesClient(ModContainer container) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        ScannerToolItem.setClientScanner(DepositScanner::scanAndMark);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Some client setup code
        ResourceNodes.LOGGER.info("HELLO FROM CLIENT SETUP");
        ResourceNodes.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }

    @SubscribeEvent
    static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerBlock(new ResourceNodeClientExtensions(), ResourceNodes.nodes().blocks().stream().map(DeferredBlock::get).toArray(Block[]::new));
    }

    /**
     * Added node types without their own texture use the {@code reliablyrenewable:block/tinted_node}
     * model, whose ore overlay (tint index 0) takes the type's color. Built-in models have no tinted
     * faces, so they are left alone.
     */
    @SubscribeEvent
    static void registerBlockTints(RegisterColorHandlersEvent.BlockTintSources event) {
        for (NodeType type : NodeType.values()) {
            if (!type.isBuiltin()) {
                event.register(List.of(BlockTintSources.constant(ARGB.opaque(type.color()))),
                        ResourceNodes.nodes().blocks(type).stream().map(DeferredBlock::get).toArray(Block[]::new));
            }
        }
    }

    @SubscribeEvent
    static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, Identifier.fromNamespaceAndPath(ResourceNodes.MODID, "deposit_waypoints"), new DepositWaypointLayer());
    }

    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Post event) {
        DepositMarkers.tick();
    }

    @SubscribeEvent
    static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        DepositMarkers.clear();
    }
}
