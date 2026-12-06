package com.ammonium.resourcenodes.compat.kubejs;

import java.util.Map;
import java.util.Optional;

import com.ammonium.resourcenodes.block.NodeType;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.script.ScriptType;

/**
 * Turns the changes of a {@code ReliablyRenewableEvents.deposits} script into world generation data,
 * in the same shape as the datagen output for the built-in deposits. KubeJS's generated data pack
 * loads after the mods' data, so its entries replace the built-in ones of the same name.
 */
final class DepositResources {
    private DepositResources() {
    }

    /** Posts the deposits event to the server scripts and writes what they changed. */
    static void generate(KubeDataGenerator generator) {
        if (!ReliablyRenewableEvents.DEPOSITS.hasListeners()) {
            return;
        }
        DepositsKubeEvent event = new DepositsKubeEvent();
        ReliablyRenewableEvents.DEPOSITS.post(ScriptType.SERVER, event);
        event.changes().forEach((kind, changes) -> {
            for (Map.Entry<NodeType, Optional<DepositBuilder<?>>> change : changes.entrySet()) {
                NodeType type = change.getKey();
                change.getValue().ifPresentOrElse(
                        deposit -> write(generator, kind, type, deposit),
                        () -> remove(generator, kind, type));
            }
        });
    }

    private static void write(KubeDataGenerator generator, DepositKind kind, NodeType type, DepositBuilder<?> deposit) {
        String id = kind.entryId(type).toString();

        JsonObject nodeCount = new JsonObject();
        nodeCount.addProperty("type", "minecraft:uniform");
        nodeCount.addProperty("min_inclusive", deposit.minNodes);
        nodeCount.addProperty("max_inclusive", deposit.maxNodes);
        JsonObject config = new JsonObject();
        config.addProperty("node_type", type.getSerializedName());
        config.add("node_count", nodeCount);
        JsonObject configuredFeature = new JsonObject();
        configuredFeature.addProperty("type", kind.feature().toString());
        configuredFeature.add("config", config);
        generator.json(kind.entryId(type).withPrefix("worldgen/configured_feature/"), configuredFeature);

        JsonArray placement = new JsonArray();
        JsonObject rarity = new JsonObject();
        rarity.addProperty("type", "minecraft:rarity_filter");
        rarity.addProperty("chance", deposit.rarity);
        placement.add(rarity);
        placement.add(typeOnly("minecraft:in_square"));
        if (deposit instanceof DepositBuilder.Pocket pocket) {
            JsonObject height = new JsonObject();
            height.addProperty("type", "minecraft:uniform");
            height.add("min_inclusive", absolute(pocket.minY));
            height.add("max_inclusive", absolute(pocket.maxY));
            JsonObject heightRange = new JsonObject();
            heightRange.addProperty("type", "minecraft:height_range");
            heightRange.add("height", height);
            placement.add(heightRange);
        } else {
            JsonObject heightmap = new JsonObject();
            heightmap.addProperty("type", "minecraft:heightmap");
            heightmap.addProperty("heightmap", "WORLD_SURFACE_WG");
            placement.add(heightmap);
        }
        placement.add(typeOnly("minecraft:biome"));
        JsonObject placedFeature = new JsonObject();
        placedFeature.addProperty("feature", id);
        placedFeature.add("placement", placement);
        generator.json(kind.entryId(type).withPrefix("worldgen/placed_feature/"), placedFeature);

        JsonObject biomeModifier = new JsonObject();
        biomeModifier.addProperty("type", "neoforge:add_features");
        biomeModifier.addProperty("biomes", deposit.biomes);
        biomeModifier.addProperty("features", id);
        biomeModifier.addProperty("step", kind.step());
        generator.json(kind.entryId(type).withPrefix("neoforge/biome_modifier/"), biomeModifier);
    }

    /**
     * Replaces the deposit's biome modifier with one that does nothing: it adds no features to no
     * biomes (NeoForge has no empty biome modifier type). The configured and placed features of
     * built-in deposits stay registered but are no longer added to any biome.
     */
    private static void remove(KubeDataGenerator generator, DepositKind kind, NodeType type) {
        JsonObject biomeModifier = new JsonObject();
        biomeModifier.addProperty("type", "neoforge:add_features");
        biomeModifier.add("biomes", new JsonArray());
        biomeModifier.add("features", new JsonArray());
        biomeModifier.addProperty("step", kind.step());
        generator.json(kind.entryId(type).withPrefix("neoforge/biome_modifier/"), biomeModifier);
    }

    private static JsonObject typeOnly(String type) {
        JsonObject json = new JsonObject();
        json.addProperty("type", type);
        return json;
    }

    private static JsonObject absolute(int y) {
        JsonObject json = new JsonObject();
        json.addProperty("absolute", y);
        return json;
    }
}
