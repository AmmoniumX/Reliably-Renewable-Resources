package com.ammonium.resourcenodes.worldgen;

import com.ammonium.resourcenodes.block.NodeType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * Configuration shared by the node deposit features ({@link NodePocketFeature} and
 * {@link NodeBoulderFeature}).
 *
 * @param nodeType  the ore every node in the deposit is made of
 * @param nodeCount how many nodes the deposit places, limited by how many spots its shape has
 */
public record NodeDepositConfiguration(NodeType nodeType, IntProvider nodeCount) implements FeatureConfiguration {
    private static final int MAX_NODES = 64;

    public static final Codec<NodeDepositConfiguration> CODEC = RecordCodecBuilder.create(i -> i.group(
            NodeType.CODEC.fieldOf("node_type").forGetter(NodeDepositConfiguration::nodeType),
            IntProviders.codec(1, MAX_NODES).fieldOf("node_count").forGetter(NodeDepositConfiguration::nodeCount)
    ).apply(i, NodeDepositConfiguration::new));
}
