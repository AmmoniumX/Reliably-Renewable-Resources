package com.ammonium.resourcenodes;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import com.ammonium.resourcenodes.block.NodeBlocks;
import com.ammonium.resourcenodes.block.NodeType;
import com.ammonium.resourcenodes.compat.ModNode;
import com.ammonium.resourcenodes.compat.NodeTypeCondition;
import com.ammonium.resourcenodes.compat.kubejs.KubeJSNodeTypes;
import com.ammonium.resourcenodes.item.NodeActivatorItem;
import com.ammonium.resourcenodes.item.ScannerToolItem;
import com.ammonium.resourcenodes.worldgen.NodeBoulderFeature;
import com.ammonium.resourcenodes.worldgen.NodePocketFeature;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Blocks;
import com.mojang.serialization.MapCodec;

import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.data.loading.DatagenModLoader;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(ResourceNodes.MODID)
public class ResourceNodes {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "resourcenodes";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    // Create a Deferred Register to hold Blocks which will all be registered under the "resourcenodes" namespace
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    // Create a Deferred Register to hold Items which will all be registered under the "resourcenodes" namespace
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    // Create a Deferred Register to hold world generation Features which will all be registered under the "resourcenodes" namespace
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, MODID);
    // Data load conditions, for the data of node types that only exist in some setups
    public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS = DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, MODID);

    // Ore nodes: drop the vanilla ore's loot, then stay in the world as unbreakable emptied nodes until they refill.
    // Registered at the first RegisterEvent, once every node type (including KubeJS ones) is known.
    private static @Nullable NodeBlocks nodes;

    // Turns inactive (world generated) nodes into renewable ones
    public static final DeferredItem<NodeActivatorItem> NODE_ACTIVATOR = ITEMS.registerItem("node_activator", NodeActivatorItem::new);

    // Marks nearby node deposits on the locator bar
    public static final DeferredItem<ScannerToolItem> SCANNER_TOOL = ITEMS.registerItem("scanner_tool", ScannerToolItem::new, p -> p.stacksTo(1));

    // Clusters of inactive nodes in the rock, placed by world generation
    public static final DeferredHolder<Feature<?>, NodePocketFeature> NODE_POCKET = FEATURES.register("node_pocket", NodePocketFeature::new);
    // Stone boulders on the surface with inactive nodes in their tops, placed by world generation
    public static final DeferredHolder<Feature<?>, NodeBoulderFeature> NODE_BOULDER = FEATURES.register("node_boulder", NodeBoulderFeature::new);

    // True while a node type of the given name exists
    public static final DeferredHolder<MapCodec<? extends ICondition>, MapCodec<NodeTypeCondition>> NODE_TYPE_CONDITION = CONDITIONS.register("node_type", () -> NodeTypeCondition.CODEC);

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public ResourceNodes(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        // Adds the node blocks to BLOCKS and ITEMS before those registers fire, so this runs first
        modEventBus.addListener(EventPriority.HIGHEST, ResourceNodes::registerNodeBlocks);
        // Register the Deferred Register to the mod event bus so blocks get registered
        BLOCKS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so items get registered
        ITEMS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so features get registered
        FEATURES.register(modEventBus);
        CONDITIONS.register(modEventBus);

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (ResourceNodes) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        modContainer.registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
        // Loaded right away, so it is read before the node blocks are registered
        modContainer.registerConfig(ModConfig.Type.STARTUP, StartupConfig.SPEC);
    }

    /** Every node block and item. Only available once registration has started. */
    public static NodeBlocks nodes() {
        if (nodes == null) {
            throw new IllegalStateException("Node blocks are not registered yet");
        }
        return nodes;
    }

    /**
     * On the first registry event, collects the node types added by KubeJS startup scripts (the
     * scripts have already run by now, in KubeJS's constructor) and the types for the ores of
     * other loaded mods, then registers a block and item for every type. Block and item registry
     * events come later, so the deferred registers still accept the entries.
     * <p>
     * Script types come first, so a script can replace a type for another mod's ore by adding one
     * of the same name. Datagen skips the scripts and adds every type for other mods' ores, to
     * generate all of their resources.
     */
    private static void registerNodeBlocks(RegisterEvent event) {
        if (nodes != null) {
            return;
        }
        boolean datagen = DatagenModLoader.isRunningDataGen();
        if (!datagen && ModList.get().isLoaded("kubejs")) {
            KubeJSNodeTypes.register();
        }
        ModNode.registerAvailable(datagen);
        NodeType.freeze();
        nodes = NodeBlocks.register(BLOCKS, ITEMS);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // Some common setup code
        LOGGER.info("HELLO FROM COMMON SETUP");

        if (Config.LOG_DIRT_BLOCK.getAsBoolean()) {
            LOGGER.info("DIRT BLOCK >> {}", BuiltInRegistries.BLOCK.getKey(Blocks.DIRT));
        }

        LOGGER.info("{}{}", Config.MAGIC_NUMBER_INTRODUCTION.get(), Config.MAGIC_NUMBER.getAsInt());

        Config.ITEM_STRINGS.get().forEach((item) -> LOGGER.info("ITEM >> {}", item));
    }

    // Add the mod's blocks and items to the vanilla creative tabs
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            nodes().items().forEach(event::accept);
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(NODE_ACTIVATOR);
            event.accept(SCANNER_TOOL);
        }
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // Do something when the server starts
        LOGGER.info("HELLO from server starting");
    }
}
