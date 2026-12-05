package com.ammonium.resourcenodes.datagen;

import com.ammonium.resourcenodes.block.NodeType;

import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;

/**
 * How often surface node boulders of a {@link NodeType} generate, and how many nodes they hold.
 * Boulders are rarer than the type's underground pockets, and use the same biomes
 * ({@link NodeSiteData#biomes()}).
 *
 * @param rarity    a boulder generates on average once every this many chunks
 * @param nodeCount how many nodes each boulder places
 */
record NodeBoulderData(int rarity, IntProvider nodeCount) {
    static NodeBoulderData of(NodeType type) {
        return switch (type) {
            case COAL -> new NodeBoulderData(64, UniformInt.of(4, 7));
            case IRON -> new NodeBoulderData(96, UniformInt.of(4, 7));
            case COPPER -> new NodeBoulderData(96, UniformInt.of(4, 7));
            case GOLD -> new NodeBoulderData(160, UniformInt.of(3, 5));
            case REDSTONE -> new NodeBoulderData(160, UniformInt.of(3, 6));
            case EMERALD -> new NodeBoulderData(160, UniformInt.of(2, 4));
            case LAPIS -> new NodeBoulderData(160, UniformInt.of(3, 5));
            case DIAMOND -> new NodeBoulderData(256, UniformInt.of(2, 4));
        };
    }
}
