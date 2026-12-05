package com.ammonium.resourcenodes.compat.kubejs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.ammonium.resourcenodes.block.NodeType;
import com.ammonium.resourcenodes.block.NodeVariant;

import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/**
 * A node type added by a KubeJS startup script, with everything needed to generate its assets and
 * data at runtime (see {@link AddedNodeResources}).
 *
 * @param type         the registered type
 * @param displayName  English name, without the variant prefix or the "Node" suffix
 * @param drop         id of the item a node drops
 * @param minCount     minimum number of items a full node drops, before Fortune
 * @param maxCount     maximum number of items a full node drops, before Fortune
 * @param uniformBonus true to use the uniform Fortune bonus (like redstone) instead of the ore bonus
 * @param toolTier     tag of the nodes that need at least this tool, or null if any pickaxe works
 * @param textures     the texture of each variant that has its own; variants without one use the
 *                     tinted overlay model
 */
record AddedNode(NodeType type, String displayName, Identifier drop, float minCount, float maxCount, boolean uniformBonus,
        @Nullable TagKey<Block> toolTier, Map<NodeVariant, Identifier> textures) {
    private static final List<AddedNode> ALL = new ArrayList<>();

    static void add(AddedNode node) {
        ALL.add(node);
    }

    /** Every node type added by scripts, in the order they were added. */
    static List<AddedNode> all() {
        return Collections.unmodifiableList(ALL);
    }
}
