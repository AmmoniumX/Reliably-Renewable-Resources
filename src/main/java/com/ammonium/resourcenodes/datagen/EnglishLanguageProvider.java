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
        for (NodeType type : NodeType.BUILTIN) {
            String typeName = NodeTypeData.of(type).displayName();
            for (NodeVariant variant : NodeVariant.values()) {
                this.add(ResourceNodes.nodes().get(type, variant).get(), variantPrefix(variant) + typeName + " Node");
            }
        }

        this.add(ResourceNodes.NODE_ACTIVATOR.get(), "Node Activator");
        this.add(ResourceNodes.SCANNER_TOOL.get(), "Scanner Tool");
        this.add("message.reliablyrenewable.scanner_tool.found_one", "Found %s deposit within %s blocks");
        this.add("message.reliablyrenewable.scanner_tool.found", "Found %s deposits within %s blocks");
        this.add("message.reliablyrenewable.node.activated", "%s activated");
        this.add("message.reliablyrenewable.node.deactivated", "%s deactivated");
        this.add("message.reliablyrenewable.node.cannot_deactivate_emptied", "An emptied node can't be deactivated until it refills");
        this.add("advancements.reliablyrenewable.look_at_node.title", "Resource Nodes");
        this.add("advancements.reliablyrenewable.look_at_node.description", "Find a resource node, a renewable source of ore");
        this.add("advancements.reliablyrenewable.break_inactive_node.title", "Should've read the guide first");
        this.add("advancements.reliablyrenewable.break_inactive_node.description", "Break a resource node without activating it first");
        this.add("book.reliablyrenewable.field_guide.name", "Resource Nodes Field Guide");
        this.add("book.reliablyrenewable.field_guide.landing", "A guide to $(item)Resource Nodes$(): renewable ore deposits that can be mined again and again once activated.");

        this.add("reliablyrenewable.configuration.title", "Reliably Renewable Resources Configs");
        this.add("reliablyrenewable.configuration.section.reliablyrenewable.common.toml", "Reliably Renewable Resources Configs");
        this.add("reliablyrenewable.configuration.section.reliablyrenewable.common.toml.title", "Reliably Renewable Resources Configs");
        this.add("reliablyrenewable.configuration.items", "Item List");
        this.add("reliablyrenewable.configuration.logDirtBlock", "Log Dirt Block");
        this.add("reliablyrenewable.configuration.magicNumberIntroduction", "Magic Number Text");
        this.add("reliablyrenewable.configuration.magicNumber", "Magic Number");

        this.add("reliablyrenewable.configuration.section.reliablyrenewable.server.toml", "Reliably Renewable Resources Server Configs");
        this.add("reliablyrenewable.configuration.section.reliablyrenewable.server.toml.title", "Reliably Renewable Resources Server Configs");
        this.add("reliablyrenewable.configuration.scannerRadius", "Scanner Radius");
        this.add("reliablyrenewable.configuration.scannerMarkerDuration", "Scanner Marker Duration");
        this.add("reliablyrenewable.configuration.scannerWaypointDistance", "Scanner Waypoint Distance");
        this.add("reliablyrenewable.configuration.scannerCooldown", "Scanner Cooldown");
        this.add("reliablyrenewable.configuration.nodeDropMultiplier", "Node Drop Multiplier");
    }

    private static String variantPrefix(NodeVariant variant) {
        return switch (variant) {
            case STONE -> "";
            case DEEPSLATE -> "Deepslate ";
        };
    }
}
