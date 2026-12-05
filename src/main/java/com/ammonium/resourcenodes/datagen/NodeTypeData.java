package com.ammonium.resourcenodes.datagen;

import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.ammonium.resourcenodes.block.NodeType;
import com.ammonium.resourcenodes.compat.ModNode;
import com.mojang.datafixers.util.Either;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/**
 * Generated-data description of a {@link NodeType}. The drops and tool tiers of built-in types match
 * the vanilla ore.
 *
 * @param displayName  English name, without the variant prefix or the "Node" suffix
 * @param drop         item dropped when the node is mined, or a tag to drop an item of
 * @param minCount     minimum number of items a full node drops, before Fortune
 * @param maxCount     maximum number of items a full node drops, before Fortune
 * @param uniformBonus true to use the uniform Fortune bonus (like redstone) instead of the ore bonus
 * @param toolTier     tag of the minimum tool tier needed, or null if any pickaxe works
 */
record NodeTypeData(String displayName, Either<Item, TagKey<Item>> drop, float minCount, float maxCount, boolean uniformBonus, @Nullable TagKey<Block> toolTier) {
    private static final Map<NodeType, NodeTypeData> DATA = Map.of(
            NodeType.COAL, new NodeTypeData("Coal", Either.left(Items.COAL), 1.0F, 1.0F, false, null),
            NodeType.IRON, new NodeTypeData("Iron", Either.left(Items.RAW_IRON), 1.0F, 1.0F, false, BlockTags.NEEDS_STONE_TOOL),
            NodeType.COPPER, new NodeTypeData("Copper", Either.left(Items.RAW_COPPER), 2.0F, 5.0F, false, BlockTags.NEEDS_STONE_TOOL),
            NodeType.GOLD, new NodeTypeData("Gold", Either.left(Items.RAW_GOLD), 1.0F, 1.0F, false, BlockTags.NEEDS_IRON_TOOL),
            NodeType.REDSTONE, new NodeTypeData("Redstone", Either.left(Items.REDSTONE), 4.0F, 5.0F, true, BlockTags.NEEDS_IRON_TOOL),
            NodeType.EMERALD, new NodeTypeData("Emerald", Either.left(Items.EMERALD), 1.0F, 1.0F, false, BlockTags.NEEDS_IRON_TOOL),
            NodeType.LAPIS, new NodeTypeData("Lapis Lazuli", Either.left(Items.LAPIS_LAZULI), 4.0F, 9.0F, false, BlockTags.NEEDS_STONE_TOOL),
            NodeType.DIAMOND, new NodeTypeData("Diamond", Either.left(Items.DIAMOND), 1.0F, 1.0F, false, BlockTags.NEEDS_IRON_TOOL));

    /** The data of a built-in type or a type for another mod's ore ({@link ModNode}). */
    static NodeTypeData of(NodeType type) {
        NodeTypeData data = DATA.get(type);
        if (data != null) {
            return data;
        }
        ModNode node = ModNode.byName(type.getSerializedName()).orElseThrow(() -> new IllegalStateException("No generated data for node type " + type));
        return new NodeTypeData(node.displayName(), Either.right(node.drop()), node.minCount(), node.maxCount(), false, node.toolTier());
    }
}
