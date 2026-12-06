package com.ammonium.resourcenodes.datagen;

import java.util.Map;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import com.ammonium.resourcenodes.block.NodeType;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/**
 * Generated-data description of a {@link NodeType}. A full node drops twice what the vanilla ore
 * drops, and needs the same tool tier.
 *
 * @param displayName  English name, without the variant prefix or the "Node" suffix
 * @param drop         item dropped when the node is mined
 * @param minCount     minimum number of items a full node drops, before Fortune
 * @param maxCount     maximum number of items a full node drops, before Fortune
 * @param uniformBonus true to use the uniform Fortune bonus (like redstone) instead of the ore bonus
 * @param toolTier     tag of the minimum tool tier needed, or null if any pickaxe works
 */
record NodeTypeData(String displayName, Item drop, float minCount, float maxCount, boolean uniformBonus, @Nullable TagKey<Block> toolTier) {
    private static final Map<NodeType, NodeTypeData> DATA = Map.of(
            NodeType.COAL, new NodeTypeData("Coal", Items.COAL, 1.0F, 1.0F, false, null),
            NodeType.IRON, new NodeTypeData("Iron", Items.RAW_IRON, 1.0F, 1.0F, false, BlockTags.NEEDS_STONE_TOOL),
            NodeType.COPPER, new NodeTypeData("Copper", Items.RAW_COPPER, 2.0F, 5.0F, false, BlockTags.NEEDS_STONE_TOOL),
            NodeType.GOLD, new NodeTypeData("Gold", Items.RAW_GOLD, 1.0F, 1.0F, false, BlockTags.NEEDS_IRON_TOOL),
            NodeType.REDSTONE, new NodeTypeData("Redstone", Items.REDSTONE, 4.0F, 5.0F, true, BlockTags.NEEDS_IRON_TOOL),
            NodeType.EMERALD, new NodeTypeData("Emerald", Items.EMERALD, 1.0F, 1.0F, false, BlockTags.NEEDS_IRON_TOOL),
            NodeType.LAPIS, new NodeTypeData("Lapis Lazuli", Items.LAPIS_LAZULI, 4.0F, 9.0F, false, BlockTags.NEEDS_STONE_TOOL),
            NodeType.DIAMOND, new NodeTypeData("Diamond", Items.DIAMOND, 1.0F, 1.0F, false, BlockTags.NEEDS_IRON_TOOL));

    /** The data of a built-in type. */
    static NodeTypeData of(NodeType type) {
        return Objects.requireNonNull(DATA.get(type), () -> "No generated data for node type " + type);
    }
}
