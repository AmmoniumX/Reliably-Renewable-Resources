package com.ammonium.resourcenodes.datagen;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.ammonium.resourcenodes.ResourceNodes;
import com.ammonium.resourcenodes.block.NodeType;
import com.ammonium.resourcenodes.compat.NodeTypeCondition;
import com.ammonium.resourcenodes.worldgen.NodeDepositConfiguration;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * World generation entries for node deposits. Every {@link NodeType} gets a configured feature,
 * placed feature and biome modifier for each kind of deposit:
 * <ul>
 *     <li>{@code <type>_node_pocket}: underground pockets, using {@link NodeSiteData}</li>
 *     <li>{@code <type>_node_boulder}: surface boulders, using {@link NodeBoulderData}. Types
 *     without boulder settings get no boulder entries.</li>
 * </ul>
 */
final class NodeWorldgen {
    private static final String POCKET = "_node_pocket";
    private static final String BOULDER = "_node_boulder";

    private NodeWorldgen() {
    }

    /**
     * Load conditions of the entries of types for other mods' ores: they only load while the type
     * exists, since their configurations name the type.
     */
    static Map<ResourceKey<?>, List<ICondition>> conditions() {
        Map<ResourceKey<?>, List<ICondition>> conditions = new HashMap<>();
        for (NodeType type : NodeType.values()) {
            if (type.isBuiltin()) {
                continue;
            }
            List<ICondition> condition = List.of(new NodeTypeCondition(type.getSerializedName()));
            for (String suffix : List.of(POCKET, BOULDER)) {
                conditions.put(key(Registries.CONFIGURED_FEATURE, type, suffix), condition);
                conditions.put(key(Registries.PLACED_FEATURE, type, suffix), condition);
                conditions.put(key(NeoForgeRegistries.Keys.BIOME_MODIFIERS, type, suffix), condition);
            }
        }
        return conditions;
    }

    static RegistrySetBuilder registrySetBuilder() {
        return new RegistrySetBuilder()
                .add(Registries.CONFIGURED_FEATURE, NodeWorldgen::configuredFeatures)
                .add(Registries.PLACED_FEATURE, NodeWorldgen::placedFeatures)
                .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, NodeWorldgen::biomeModifiers);
    }

    private static void configuredFeatures(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        for (NodeType type : NodeType.values()) {
            context.register(key(Registries.CONFIGURED_FEATURE, type, POCKET), new ConfiguredFeature<>(ResourceNodes.NODE_POCKET.get(),
                    new NodeDepositConfiguration(type, NodeSiteData.of(type).nodeCount())));
            NodeBoulderData.of(type).ifPresent(boulder -> context.register(key(Registries.CONFIGURED_FEATURE, type, BOULDER),
                    new ConfiguredFeature<>(ResourceNodes.NODE_BOULDER.get(), new NodeDepositConfiguration(type, boulder.nodeCount()))));
        }
    }

    private static void placedFeatures(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);
        for (NodeType type : NodeType.values()) {
            NodeSiteData site = NodeSiteData.of(type);
            context.register(key(Registries.PLACED_FEATURE, type, POCKET), new PlacedFeature(
                    configuredFeatures.getOrThrow(key(Registries.CONFIGURED_FEATURE, type, POCKET)),
                    List.of(
                            RarityFilter.onAverageOnceEvery(site.rarity()),
                            InSquarePlacement.spread(),
                            HeightRangePlacement.uniform(VerticalAnchor.absolute(site.minY()), VerticalAnchor.absolute(site.maxY())),
                            BiomeFilter.biome())));
            NodeBoulderData.of(type).ifPresent(boulder -> context.register(key(Registries.PLACED_FEATURE, type, BOULDER), new PlacedFeature(
                    configuredFeatures.getOrThrow(key(Registries.CONFIGURED_FEATURE, type, BOULDER)),
                    List.of(
                            RarityFilter.onAverageOnceEvery(boulder.rarity()),
                            InSquarePlacement.spread(),
                            PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                            BiomeFilter.biome()))));
        }
    }

    private static void biomeModifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> placedFeatures = context.lookup(Registries.PLACED_FEATURE);
        for (NodeType type : NodeType.values()) {
            HolderSet<Biome> typeBiomes = biomes.getOrThrow(NodeSiteData.of(type).biomes());
            context.register(key(NeoForgeRegistries.Keys.BIOME_MODIFIERS, type, POCKET), new BiomeModifiers.AddFeaturesBiomeModifier(
                    typeBiomes,
                    HolderSet.direct(placedFeatures.getOrThrow(key(Registries.PLACED_FEATURE, type, POCKET))),
                    GenerationStep.Decoration.UNDERGROUND_STRUCTURES));
            if (NodeBoulderData.of(type).isPresent()) {
                // Same step as vanilla's forest rocks: after the terrain, before trees and plants.
                context.register(key(NeoForgeRegistries.Keys.BIOME_MODIFIERS, type, BOULDER), new BiomeModifiers.AddFeaturesBiomeModifier(
                        typeBiomes,
                        HolderSet.direct(placedFeatures.getOrThrow(key(Registries.PLACED_FEATURE, type, BOULDER))),
                        GenerationStep.Decoration.LOCAL_MODIFICATIONS));
            }
        }
    }

    private static <T> ResourceKey<T> key(ResourceKey<? extends Registry<T>> registry, NodeType type, String suffix) {
        return ResourceKey.create(registry, Identifier.fromNamespaceAndPath(ResourceNodes.MODID, type.getSerializedName() + suffix));
    }
}
