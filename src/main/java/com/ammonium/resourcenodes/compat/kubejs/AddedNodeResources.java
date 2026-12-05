package com.ammonium.resourcenodes.compat.kubejs;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.ammonium.resourcenodes.ResourceNodes;
import com.ammonium.resourcenodes.block.NodeState;
import com.ammonium.resourcenodes.block.NodeTags;
import com.ammonium.resourcenodes.block.NodeVariant;
import com.ammonium.resourcenodes.block.ResourceNodeBlock;
import com.ammonium.resourcenodes.client.NodeIconImages;
import com.ammonium.resourcenodes.client.NodeIcons;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.script.ScriptType;
import dev.latvian.mods.kubejs.script.data.GeneratedData;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/**
 * Generates, into KubeJS's virtual packs, the resources that datagen makes for the built-in node
 * types, for the types added by scripts ({@link AddedNode}). The output matches the datagen output.
 */
final class AddedNodeResources {
    private static final String MODID = ResourceNodes.MODID;

    private AddedNodeResources() {
    }

    /** Loot tables and tool tags. */
    static void generateData(KubeDataGenerator generator) {
        Map<TagKey<Block>, List<String>> tags = new LinkedHashMap<>();
        for (AddedNode node : AddedNode.all()) {
            boolean dropExists = BuiltInRegistries.ITEM.containsKey(node.drop());
            if (!dropExists) {
                ScriptType.SERVER.console.error("Resource node '" + node.type() + "' drops unknown item " + node.drop() + ", so it drops nothing");
            }
            for (NodeVariant variant : NodeVariant.values()) {
                String blockId = variant.blockId(node.type());
                if (dropExists) {
                    generator.json(id("loot_table/blocks/" + blockId), lootTable(node, blockId));
                }
                tags.computeIfAbsent(NodeTags.ADDED_MINEABLE_WITH_PICKAXE, t -> new ArrayList<>()).add(MODID + ":" + blockId);
                if (node.toolTier() != null) {
                    tags.computeIfAbsent(node.toolTier(), t -> new ArrayList<>()).add(MODID + ":" + blockId);
                }
            }
        }
        tags.forEach((tag, blocks) -> {
            JsonObject json = new JsonObject();
            JsonArray values = new JsonArray();
            blocks.forEach(values::add);
            json.add("values", values);
            generator.json(tag.location().withPrefix("tags/block/"), json);
        });
    }

    /** Block states, models, item definitions and scanner icons. */
    static void generateAssets(KubeAssetGenerator generator) {
        for (AddedNode node : AddedNode.all()) {
            for (NodeVariant variant : NodeVariant.values()) {
                String blockId = variant.blockId(node.type());
                Identifier texture = node.textures().get(variant);
                String model = MODID + ":block/" + blockId;

                JsonObject blockModel = new JsonObject();
                JsonObject textures = new JsonObject();
                if (texture != null) {
                    blockModel.addProperty("parent", "minecraft:block/cube_all");
                    textures.addProperty("all", texture.toString());
                } else {
                    // Stone or deepslate node texture with the ore spots tinted in the type's color.
                    blockModel.addProperty("parent", MODID + ":block/tinted_node");
                    textures.addProperty("base", MODID + ":block/" + variant.prefix() + "empty_node");
                }
                blockModel.add("textures", textures);
                generator.json(id("models/block/" + blockId), blockModel);

                JsonObject variants = new JsonObject();
                String state = ResourceNodeBlock.NODE_STATE.getName() + "=";
                variants.add(state + NodeState.INACTIVE.getSerializedName(), modelRef(model));
                variants.add(state + NodeState.FULL.getSerializedName(), modelRef(model));
                variants.add(state + NodeState.EMPTIED.getSerializedName(), modelRef(MODID + ":block/" + variant.prefix() + "empty_node"));
                JsonObject blockState = new JsonObject();
                blockState.add("variants", variants);
                generator.json(id("blockstates/" + blockId), blockState);

                JsonObject itemModel = new JsonObject();
                itemModel.addProperty("type", "minecraft:model");
                itemModel.addProperty("model", model);
                if (texture == null) {
                    JsonObject tint = new JsonObject();
                    tint.addProperty("type", "minecraft:constant");
                    tint.addProperty("value", node.type().color());
                    JsonArray tints = new JsonArray();
                    tints.add(tint);
                    itemModel.add("tints", tints);
                }
                JsonObject item = new JsonObject();
                item.add("model", itemModel);
                generator.json(id("items/" + blockId), item);
            }

            JsonArray sprites = new JsonArray();
            for (int size = 0; size < NodeIcons.SIZES; size++) {
                Identifier sprite = NodeIcons.sprite(node.type(), size);
                sprites.add(sprite.toString());
                byte[] png = NodeIconImages.iconPng(size, node.type().color());
                generator.add(new GeneratedData(sprite.withPath(p -> "textures/gui/sprites/hud/locator_bar_dot/" + p + ".png"), () -> png));
            }
            JsonObject style = new JsonObject();
            style.addProperty("near_distance", NodeIcons.NEAR_DISTANCE);
            style.addProperty("far_distance", NodeIcons.FAR_DISTANCE);
            style.add("sprites", sprites);
            generator.json(NodeIcons.style(node.type()).identifier().withPrefix("waypoint_style/"), style);
        }
    }

    /** English block names. Other languages can be added with KubeJS lang files or a resource pack. */
    static void generateLang(LangKubeEvent event) {
        if (!event.lang().equals("en_us")) {
            return;
        }
        for (AddedNode node : AddedNode.all()) {
            for (NodeVariant variant : NodeVariant.values()) {
                String prefix = variant == NodeVariant.DEEPSLATE ? "Deepslate " : "";
                event.add(MODID, "block." + MODID + "." + variant.blockId(node.type()), prefix + node.displayName() + " Node");
            }
        }
    }

    /** The same table {@code NodeLootSubProvider} generates for built-in nodes. */
    private static JsonObject lootTable(AddedNode node, String blockId) {
        JsonObject inactiveCondition = new JsonObject();
        inactiveCondition.addProperty("condition", "minecraft:block_state_property");
        inactiveCondition.addProperty("block", MODID + ":" + blockId);
        JsonObject properties = new JsonObject();
        properties.addProperty(ResourceNodeBlock.NODE_STATE.getName(), NodeState.INACTIVE.getSerializedName());
        inactiveCondition.add("properties", properties);

        JsonObject inactive = dropEntry(node,
                node.minCount() * ResourceNodeBlock.INACTIVE_MIN_DROP_MULTIPLIER, node.maxCount() * ResourceNodeBlock.INACTIVE_MAX_DROP_MULTIPLIER);
        JsonArray conditions = new JsonArray();
        conditions.add(inactiveCondition);
        inactive.add("conditions", conditions);
        JsonObject full = dropEntry(node, node.minCount(), node.maxCount());

        JsonObject alternatives = new JsonObject();
        alternatives.addProperty("type", "minecraft:alternatives");
        JsonArray children = new JsonArray();
        children.add(inactive);
        children.add(full);
        alternatives.add("children", children);

        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1.0);
        pool.addProperty("bonus_rolls", 0.0);
        JsonArray entries = new JsonArray();
        entries.add(alternatives);
        pool.add("entries", entries);

        JsonObject table = new JsonObject();
        table.addProperty("type", "minecraft:block");
        JsonArray pools = new JsonArray();
        pools.add(pool);
        table.add("pools", pools);
        table.addProperty("random_sequence", MODID + ":blocks/" + blockId);
        return table;
    }

    private static JsonObject dropEntry(AddedNode node, float min, float max) {
        JsonArray functions = new JsonArray();
        if (min != 1.0F || max != 1.0F) {
            JsonObject count = new JsonObject();
            count.addProperty("type", "minecraft:uniform");
            count.addProperty("min", min);
            count.addProperty("max", max);
            JsonObject setCount = new JsonObject();
            setCount.addProperty("function", "minecraft:set_count");
            setCount.add("count", count);
            setCount.addProperty("add", false);
            functions.add(setCount);
        }
        JsonObject fortune = new JsonObject();
        fortune.addProperty("function", "minecraft:apply_bonus");
        fortune.addProperty("enchantment", "minecraft:fortune");
        if (node.uniformBonus()) {
            fortune.addProperty("formula", "minecraft:uniform_bonus_count");
            JsonObject parameters = new JsonObject();
            parameters.addProperty("bonusMultiplier", 1);
            fortune.add("parameters", parameters);
        } else {
            fortune.addProperty("formula", "minecraft:ore_drops");
        }
        functions.add(fortune);
        JsonObject explosionDecay = new JsonObject();
        explosionDecay.addProperty("function", "minecraft:explosion_decay");
        functions.add(explosionDecay);

        JsonObject entry = new JsonObject();
        entry.addProperty("type", "minecraft:item");
        entry.addProperty("name", node.drop().toString());
        entry.add("functions", functions);
        return entry;
    }

    private static JsonElement modelRef(String model) {
        JsonObject ref = new JsonObject();
        ref.addProperty("model", model);
        return ref;
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
}
