package com.ammonium.resourcenodes.compat.kubejs;

import com.ammonium.resourcenodes.ResourceNodes;
import com.ammonium.resourcenodes.block.NodeType;

import net.minecraft.resources.Identifier;

/**
 * The two kinds of node deposit. Their world generation entries use the same names as the
 * built-in ones ({@code reliablyrenewable:<type>_node_pocket} and {@code reliablyrenewable:<type>_node_boulder}),
 * so generating an entry for a built-in type replaces it.
 */
enum DepositKind {
    POCKET("_node_pocket", "node_pocket", "underground_structures"),
    BOULDER("_node_boulder", "node_boulder", "local_modifications");

    private final String suffix;
    private final String feature;
    private final String step;

    DepositKind(String suffix, String feature, String step) {
        this.suffix = suffix;
        this.feature = feature;
        this.step = step;
    }

    /** Name of the type's configured feature, placed feature and biome modifier of this kind. */
    Identifier entryId(NodeType type) {
        return Identifier.fromNamespaceAndPath(ResourceNodes.MODID, type.getSerializedName() + this.suffix);
    }

    /** The registered feature that places this kind of deposit. */
    Identifier feature() {
        return Identifier.fromNamespaceAndPath(ResourceNodes.MODID, this.feature);
    }

    /** The generation step the biome modifier adds the feature to, matching the built-in deposits. */
    String step() {
        return this.step;
    }
}
