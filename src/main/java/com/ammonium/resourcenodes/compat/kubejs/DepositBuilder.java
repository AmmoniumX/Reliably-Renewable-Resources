package com.ammonium.resourcenodes.compat.kubejs;

import net.minecraft.resources.Identifier;

/**
 * Settings shared by both kinds of deposit in a {@code ReliablyRenewableEvents.deposits} script. Every
 * method returns the builder, so calls can be chained.
 */
public abstract class DepositBuilder<B extends DepositBuilder<B>> {
    /** Upper limit of the deposit features' node count. */
    private static final int MAX_NODES = 64;

    int rarity;
    int minNodes;
    int maxNodes;
    String biomes = "#minecraft:is_overworld";

    DepositBuilder(int rarity, int minNodes, int maxNodes) {
        this.rarity = rarity;
        this.minNodes = minNodes;
        this.maxNodes = maxNodes;
    }

    /** A deposit generates on average once every this many chunks (in matching biomes). Higher is rarer. */
    public B rarity(int chunks) {
        if (chunks < 1) {
            throw new IllegalArgumentException("Deposit rarity must be at least 1, got " + chunks);
        }
        this.rarity = chunks;
        return this.self();
    }

    /** How many nodes each deposit places, picked uniformly from {@code min} to {@code max}. Fewer are placed if the deposit's shape runs out of spots. */
    public B nodes(int min, int max) {
        if (min < 1 || max < min || max > MAX_NODES) {
            throw new IllegalArgumentException("Deposit node counts must satisfy 1 <= min <= max <= " + MAX_NODES + ", got " + min + " to " + max);
        }
        this.minNodes = min;
        this.maxNodes = max;
        return this.self();
    }

    /** The biomes the deposit generates in: a biome tag such as {@code '#minecraft:is_overworld'} (default) or one biome such as {@code 'minecraft:plains'}. */
    public B biomes(String biomes) {
        String id = biomes.startsWith("#") ? biomes.substring(1) : biomes;
        if (Identifier.tryParse(id) == null) {
            throw new IllegalArgumentException("Invalid biome or biome tag '" + biomes + "'");
        }
        this.biomes = biomes;
        return this.self();
    }

    @SuppressWarnings("unchecked")
    private B self() {
        return (B) this;
    }

    /** Underground pockets of nodes in the rock, using stone or deepslate nodes to match the rock. */
    public static class Pocket extends DepositBuilder<Pocket> {
        int minY = -32;
        int maxY = 64;

        Pocket() {
            super(32, 3, 6);
        }

        /** The lowest and highest Y the center of a pocket can be at. */
        public Pocket height(int minY, int maxY) {
            if (maxY < minY) {
                throw new IllegalArgumentException("Pocket height must satisfy minY <= maxY, got " + minY + " to " + maxY);
            }
            this.minY = minY;
            this.maxY = maxY;
            return this;
        }
    }

    /** Stone boulders on the surface with stone nodes in their tops. */
    public static class Boulder extends DepositBuilder<Boulder> {
        Boulder() {
            super(96, 4, 7);
        }
    }
}
