package com.ammonium.resourcenodes.datagen;

import com.ammonium.resourcenodes.block.NodeType;

import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.Biome;

/**
 * Where and how often node pockets of a {@link NodeType} generate. Height ranges follow the
 * vanilla ore's range, kept a few blocks above the bedrock layer.
 *
 * @param rarity    a pocket generates on average once every this many chunks
 * @param minY      lowest Y the pocket's center can be at
 * @param maxY      highest Y the pocket's center can be at
 * @param nodeCount how many nodes each pocket places
 * @param biomes    biomes the pocket generates in
 */
record NodeSiteData(int rarity, int minY, int maxY, IntProvider nodeCount, TagKey<Biome> biomes) {
    static NodeSiteData of(NodeType type) {
        return switch (type) {
            case COAL -> new NodeSiteData(24, 0, 128, UniformInt.of(4, 7), BiomeTags.IS_OVERWORLD);
            case IRON -> new NodeSiteData(32, -24, 56, UniformInt.of(4, 7), BiomeTags.IS_OVERWORLD);
            case COPPER -> new NodeSiteData(32, -16, 112, UniformInt.of(4, 7), BiomeTags.IS_OVERWORLD);
            case GOLD -> new NodeSiteData(32, -58, 32, UniformInt.of(3, 5), BiomeTags.IS_OVERWORLD);
            case REDSTONE -> new NodeSiteData(32, -58, 16, UniformInt.of(3, 6), BiomeTags.IS_OVERWORLD);
            case EMERALD -> new NodeSiteData(32, -16, 128, UniformInt.of(2, 4), BiomeTags.IS_MOUNTAIN);
            case LAPIS -> new NodeSiteData(32, -32, 32, UniformInt.of(3, 5), BiomeTags.IS_OVERWORLD);
            case DIAMOND -> new NodeSiteData(40, -58, 16, UniformInt.of(2, 4), BiomeTags.IS_OVERWORLD);
        };
    }
}
