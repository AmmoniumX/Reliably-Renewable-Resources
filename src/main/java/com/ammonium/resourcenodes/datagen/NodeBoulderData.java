package com.ammonium.resourcenodes.datagen;

import java.util.Map;
import java.util.Optional;

import com.ammonium.resourcenodes.block.NodeType;
import com.ammonium.resourcenodes.compat.ModNode;

import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;

/**
 * How often surface node boulders of a {@link NodeType} generate, and how many nodes they hold.
 * Boulders are meant to be rarer than the type's underground pockets, and use the same biomes
 * ({@link NodeSiteData#biomes()}).
 *
 * @param rarity    a boulder generates on average once every this many chunks
 * @param nodeCount how many nodes each boulder places
 */
record NodeBoulderData(int rarity, IntProvider nodeCount) {
    private static final Map<NodeType, NodeBoulderData> DATA = Map.of(
            NodeType.COAL, new NodeBoulderData(64, UniformInt.of(4, 7)),
            NodeType.IRON, new NodeBoulderData(96, UniformInt.of(4, 7)),
            NodeType.COPPER, new NodeBoulderData(96, UniformInt.of(4, 7)),
            NodeType.GOLD, new NodeBoulderData(160, UniformInt.of(3, 5)));

    /** The boulder settings of a built-in type or a type for another mod's ore ({@link ModNode}), or empty if the type has no boulders. */
    static Optional<NodeBoulderData> of(NodeType type) {
        NodeBoulderData data = DATA.get(type);
        if (data != null) {
            return Optional.of(data);
        }
        return ModNode.byName(type.getSerializedName()).flatMap(ModNode::boulder)
                .map(boulder -> new NodeBoulderData(boulder.rarity(), UniformInt.of(boulder.minNodes(), boulder.maxNodes())));
    }
}
