package com.ammonium.resourcenodes.compat.kubejs;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.ammonium.resourcenodes.block.NodeTags;
import com.ammonium.resourcenodes.block.NodeType;
import com.ammonium.resourcenodes.block.NodeVariant;

import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/**
 * Describes one node type in a {@code ReliablyRenewableEvents.registerNodes} startup script. Every
 * method returns the builder, so calls can be chained:
 *
 * <pre>{@code
 * event.create('osmium')
 *     .displayName('Osmium')
 *     .color(0x9FB7C9)
 *     .drop('mekanism:raw_osmium', 1, 1)
 *     .toolTier('iron')
 * }</pre>
 *
 * {@link #color} and {@link #drop} are required; everything else has a default.
 */
public class NodeBuilder {
    private final String name;
    private String displayName;
    private @Nullable Integer color;
    private @Nullable Identifier drop;
    private float minCount = 1.0F;
    private float maxCount = 1.0F;
    private float hardness = NodeType.DEFAULT_HARDNESS;
    private boolean uniformBonus;
    private @Nullable TagKey<Block> toolTier = NodeTags.ADDED_NEEDS_STONE_TOOL;
    private final Map<NodeVariant, Identifier> textures = new EnumMap<>(NodeVariant.class);

    NodeBuilder(String name) {
        this.name = name;
        this.displayName = defaultDisplayName(name);
    }

    /** English name, without "Deepslate" or "Node": {@code 'Osmium'} names the blocks "Osmium Node" and "Deepslate Osmium Node". Defaults to the type name in title case. */
    public NodeBuilder displayName(String displayName) {
        this.displayName = displayName;
        return this;
    }

    /** Required. RGB color of the ore: tints the default texture, and colors the dust particles and scanner markers. */
    public NodeBuilder color(int color) {
        if (color < 0 || color > 0xFFFFFF) {
            throw new IllegalArgumentException("Node color must be an RGB value from 0x000000 to 0xFFFFFF, got " + color);
        }
        this.color = color;
        return this;
    }

    /** Required. The item a full node drops, one at a time. */
    public NodeBuilder drop(String item) {
        return this.drop(item, 1, 1);
    }

    /**
     * Required. The item a node drops, between {@code min} and {@code max} at a time before
     * Fortune. Inactive (world generated) and full nodes drop the same.
     */
    public NodeBuilder drop(String item, double min, double max) {
        if (min < 0 || max < min) {
            throw new IllegalArgumentException("Node drop counts must satisfy 0 <= min <= max, got " + min + " to " + max);
        }
        this.drop = parseId(item, "drop item");
        this.minCount = (float) min;
        this.maxCount = (float) max;
        return this;
    }

    /** How Fortune adds drops: {@code 'ore'} (default, like iron or diamond) or {@code 'uniform'} (like redstone). */
    public NodeBuilder fortune(String formula) {
        this.uniformBonus = switch (formula.toLowerCase(Locale.ROOT)) {
            case "ore" -> false;
            case "uniform" -> true;
            default -> throw new IllegalArgumentException("Unknown fortune formula '" + formula + "': use 'ore' or 'uniform'");
        };
        return this;
    }

    /** The lowest pickaxe that can mine the node: {@code 'none'} (any pickaxe), {@code 'stone'} (default), {@code 'iron'} or {@code 'diamond'}. */
    public NodeBuilder toolTier(String tier) {
        this.toolTier = switch (tier.toLowerCase(Locale.ROOT)) {
            case "none", "wood", "wooden" -> null;
            case "stone" -> NodeTags.ADDED_NEEDS_STONE_TOOL;
            case "iron" -> NodeTags.ADDED_NEEDS_IRON_TOOL;
            case "diamond" -> NodeTags.ADDED_NEEDS_DIAMOND_TOOL;
            default -> throw new IllegalArgumentException("Unknown tool tier '" + tier + "': use 'none', 'stone', 'iron' or 'diamond'");
        };
        return this;
    }

    /** How hard the node is to mine, like a block's hardness (stone is 1.5). Defaults to obsidian's, like the built-in nodes. */
    public NodeBuilder hardness(double hardness) {
        if (hardness < 0) {
            throw new IllegalArgumentException("Node hardness can't be negative, got " + hardness);
        }
        this.hardness = (float) hardness;
        return this;
    }

    /**
     * The texture of the stone node, such as {@code 'kubejs:block/osmium_node'} (the file
     * {@code kubejs/assets/kubejs/textures/block/osmium_node.png}). Without one, the node uses the
     * mod's stone node texture with its ore spots tinted in {@link #color}.
     */
    public NodeBuilder texture(String texture) {
        this.textures.put(NodeVariant.STONE, parseId(texture, "texture"));
        return this;
    }

    /** The texture of the deepslate node. Without one, the node uses the mod's deepslate node texture with its ore spots tinted in {@link #color}. */
    public NodeBuilder deepslateTexture(String texture) {
        this.textures.put(NodeVariant.DEEPSLATE, parseId(texture, "texture"));
        return this;
    }

    String name() {
        return this.name;
    }

    /** Registers the type, or throws if a required setting is missing. */
    AddedNode build() {
        if (this.color == null) {
            throw new IllegalArgumentException("Node '" + this.name + "' has no color: call .color(0xRRGGBB)");
        }
        if (this.drop == null) {
            throw new IllegalArgumentException("Node '" + this.name + "' has no drop: call .drop('modid:item')");
        }
        NodeType type = NodeType.register(this.name, this.color, this.hardness);
        return new AddedNode(type, this.displayName, this.drop, this.minCount, this.maxCount, this.uniformBonus, this.toolTier, Map.copyOf(this.textures));
    }

    private static Identifier parseId(String id, String what) {
        Identifier parsed = Identifier.tryParse(id);
        if (parsed == null) {
            throw new IllegalArgumentException("Invalid " + what + " id '" + id + "'");
        }
        return parsed;
    }

    private static String defaultDisplayName(String name) {
        StringBuilder result = new StringBuilder();
        for (String word : name.split("_")) {
            if (!word.isEmpty()) {
                if (!result.isEmpty()) {
                    result.append(' ');
                }
                result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
            }
        }
        return result.toString();
    }
}
