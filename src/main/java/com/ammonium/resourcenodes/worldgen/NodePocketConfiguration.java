package com.ammonium.resourcenodes.worldgen;

import com.ammonium.resourcenodes.block.NodeType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * Configuration of a {@link NodePocketFeature}.
 *
 * @param nodeType  the ore every node in the pocket is made of
 * @param nodeCount how many nodes the pocket places on its shell
 */
public record NodePocketConfiguration(NodeType nodeType, IntProvider nodeCount) implements FeatureConfiguration {
    public static final Codec<NodePocketConfiguration> CODEC = RecordCodecBuilder.create(i -> i.group(
            NodeType.CODEC.fieldOf("node_type").forGetter(NodePocketConfiguration::nodeType),
            IntProviders.codec(1, NodePocketFeature.MAX_NODES).fieldOf("node_count").forGetter(NodePocketConfiguration::nodeCount)
    ).apply(i, NodePocketConfiguration::new));
}
