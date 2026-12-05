package com.ammonium.resourcenodes.datagen;

import java.util.Optional;

import com.ammonium.resourcenodes.block.NodeType;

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
    /** The type's boulder settings, or empty if the type has no boulders. */
    static Optional<NodeBoulderData> of(NodeType type) {
        return switch (type) {
            case COAL -> Optional.of(new NodeBoulderData(64, UniformInt.of(4, 7)));
            case IRON -> Optional.of(new NodeBoulderData(96, UniformInt.of(4, 7)));
            case COPPER -> Optional.of(new NodeBoulderData(96, UniformInt.of(4, 7)));
            case GOLD -> Optional.of(new NodeBoulderData(160, UniformInt.of(3, 5)));
            case REDSTONE -> Optional.empty();
            case EMERALD -> Optional.empty();
            case LAPIS -> Optional.empty();
            case DIAMOND -> Optional.empty();
        };
    }
}
