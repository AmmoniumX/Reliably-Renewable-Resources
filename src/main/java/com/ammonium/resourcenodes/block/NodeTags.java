package com.ammonium.resourcenodes.block;

import java.util.Map;

import com.ammonium.resourcenodes.ResourceNodes;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/**
 * Block tags holding the node blocks of types added at runtime (see {@link NodeType#register}).
 * The vanilla tool tags include each of these as an optional tag, so filling one of them in, for
 * example from generated data, is enough to make the added nodes mineable with the right tools.
 */
public final class NodeTags {
    public static final TagKey<Block> ADDED_MINEABLE_WITH_PICKAXE = create("added_nodes/mineable/pickaxe");
    public static final TagKey<Block> ADDED_NEEDS_STONE_TOOL = create("added_nodes/needs_stone_tool");
    public static final TagKey<Block> ADDED_NEEDS_IRON_TOOL = create("added_nodes/needs_iron_tool");
    public static final TagKey<Block> ADDED_NEEDS_DIAMOND_TOOL = create("added_nodes/needs_diamond_tool");

    /** Each vanilla tag and the tag of added nodes it includes. */
    public static final Map<TagKey<Block>, TagKey<Block>> INCLUDED_IN = Map.of(
            BlockTags.MINEABLE_WITH_PICKAXE, ADDED_MINEABLE_WITH_PICKAXE,
            BlockTags.NEEDS_STONE_TOOL, ADDED_NEEDS_STONE_TOOL,
            BlockTags.NEEDS_IRON_TOOL, ADDED_NEEDS_IRON_TOOL,
            BlockTags.NEEDS_DIAMOND_TOOL, ADDED_NEEDS_DIAMOND_TOOL);

    private NodeTags() {
    }

    private static TagKey<Block> create(String path) {
        return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(ResourceNodes.MODID, path));
    }
}
