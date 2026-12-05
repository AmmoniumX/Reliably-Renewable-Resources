package com.ammonium.resourcenodes.datagen;

import java.util.Map;

import com.ammonium.resourcenodes.block.NodeType;
import com.ammonium.resourcenodes.compat.ModNode;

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
    private static final Map<NodeType, NodeSiteData> DATA = Map.of(
            NodeType.COAL, new NodeSiteData(24, 0, 128, UniformInt.of(4, 7), BiomeTags.IS_OVERWORLD),
            NodeType.IRON, new NodeSiteData(32, -24, 56, UniformInt.of(4, 7), BiomeTags.IS_OVERWORLD),
            NodeType.COPPER, new NodeSiteData(32, -16, 112, UniformInt.of(4, 7), BiomeTags.IS_OVERWORLD),
            NodeType.GOLD, new NodeSiteData(32, -58, 32, UniformInt.of(3, 5), BiomeTags.IS_OVERWORLD),
            NodeType.REDSTONE, new NodeSiteData(32, -58, 16, UniformInt.of(3, 6), BiomeTags.IS_OVERWORLD),
            NodeType.EMERALD, new NodeSiteData(32, -16, 128, UniformInt.of(2, 4), BiomeTags.IS_MOUNTAIN),
            NodeType.LAPIS, new NodeSiteData(32, -32, 32, UniformInt.of(3, 5), BiomeTags.IS_OVERWORLD),
            NodeType.DIAMOND, new NodeSiteData(40, -58, 16, UniformInt.of(2, 4), BiomeTags.IS_OVERWORLD));

    /** The pocket settings of a built-in type or a type for another mod's ore ({@link ModNode}). */
    static NodeSiteData of(NodeType type) {
        NodeSiteData data = DATA.get(type);
        if (data != null) {
            return data;
        }
        ModNode.Pocket pocket = ModNode.byName(type.getSerializedName())
                .orElseThrow(() -> new IllegalStateException("No pocket settings for node type " + type)).pocket();
        return new NodeSiteData(pocket.rarity(), pocket.minY(), pocket.maxY(), UniformInt.of(pocket.minNodes(), pocket.maxNodes()), BiomeTags.IS_OVERWORLD);
    }
}
