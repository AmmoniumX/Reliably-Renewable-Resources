package com.ammonium.resourcenodes.block;

import net.minecraft.util.StringRepresentable;

/** The lifecycle of a {@link ResourceNodeBlock}. */
public enum NodeState implements StringRepresentable {
    /** Placed by world generation. Breaks like a tougher ore until activated with a node activator. */
    INACTIVE("inactive"),
    /** Activated and ready to mine. Mining it drops loot and leaves the node {@link #EMPTIED}. */
    FULL("full"),
    /** Mined out and unbreakable. Returns to {@link #FULL} on a random tick. */
    EMPTIED("emptied");

    private final String name;

    NodeState(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    @Override
    public String toString() {
        return this.name;
    }
}
