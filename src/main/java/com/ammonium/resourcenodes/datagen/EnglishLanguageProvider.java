package com.ammonium.resourcenodes.datagen;

import com.ammonium.resourcenodes.ResourceNodes;
import com.ammonium.resourcenodes.block.NodeType;
import com.ammonium.resourcenodes.block.NodeVariant;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

/** Generates {@code en_us.json}. Every translation of the mod lives here. */
class EnglishLanguageProvider extends LanguageProvider {
    EnglishLanguageProvider(PackOutput output) {
        super(output, ResourceNodes.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        for (NodeType type : NodeType.values()) {
            String typeName = NodeTypeData.of(type).displayName();
            for (NodeVariant variant : NodeVariant.values()) {
                this.add(ResourceNodes.nodes().get(type, variant).get(), variantPrefix(variant) + typeName + " Node");
            }
        }

        this.add(ResourceNodes.NODE_ACTIVATOR.get(), "Node Activator");
        this.add(ResourceNodes.SCANNER_TOOL.get(), "Scanner Tool");
        this.add("message.resourcenodes.scanner_tool.found_one", "Found %s deposit within %s blocks");
        this.add("message.resourcenodes.scanner_tool.found", "Found %s deposits within %s blocks");
        this.add("message.resourcenodes.node.activated", "%s activated");
        this.add("message.resourcenodes.node.deactivated", "%s deactivated");
        this.add("message.resourcenodes.node.cannot_deactivate_emptied", "An emptied node can't be deactivated until it refills");
        this.add("book.resourcenodes.field_guide.name", "Resource Nodes Field Guide");
        this.add("book.resourcenodes.field_guide.landing", "A guide to $(item)Resource Nodes$(): renewable ore deposits that can be mined again and again once activated.");

        this.add("resourcenodes.configuration.title", "Resource Nodes Configs");
        this.add("resourcenodes.configuration.section.resourcenodes.common.toml", "Resource Nodes Configs");
        this.add("resourcenodes.configuration.section.resourcenodes.common.toml.title", "Resource Nodes Configs");
        this.add("resourcenodes.configuration.items", "Item List");
        this.add("resourcenodes.configuration.logDirtBlock", "Log Dirt Block");
        this.add("resourcenodes.configuration.magicNumberIntroduction", "Magic Number Text");
        this.add("resourcenodes.configuration.magicNumber", "Magic Number");

        this.add("resourcenodes.configuration.section.resourcenodes.server.toml", "Resource Nodes Server Configs");
        this.add("resourcenodes.configuration.section.resourcenodes.server.toml.title", "Resource Nodes Server Configs");
        this.add("resourcenodes.configuration.scannerRadius", "Scanner Radius");
        this.add("resourcenodes.configuration.scannerMarkerDuration", "Scanner Marker Duration");
        this.add("resourcenodes.configuration.scannerWaypointDistance", "Scanner Waypoint Distance");
        this.add("resourcenodes.configuration.scannerCooldown", "Scanner Cooldown");

        this.add("resourcenodes.configuration.section.resourcenodes.startup.toml", "Resource Nodes Startup Configs");
        this.add("resourcenodes.configuration.section.resourcenodes.startup.toml.title", "Resource Nodes Startup Configs");
        this.add("resourcenodes.configuration.disabledModNodes", "Disabled Mod Nodes");
    }

    private static String variantPrefix(NodeVariant variant) {
        return switch (variant) {
            case STONE -> "";
            case DEEPSLATE -> "Deepslate ";
        };
    }
}
