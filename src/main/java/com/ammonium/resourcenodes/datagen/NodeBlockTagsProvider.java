package com.ammonium.resourcenodes.datagen;

import java.util.concurrent.CompletableFuture;

import com.ammonium.resourcenodes.ResourceNodes;
import com.ammonium.resourcenodes.block.NodeTags;
import com.ammonium.resourcenodes.block.NodeType;
import com.ammonium.resourcenodes.block.NodeVariant;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;

/**
 * Makes every node mineable with a pickaxe of the same tier as its ore (as optional entries for
 * nodes of other mods' ores, which don't always exist), and has the
 * tool tags include the optional tags of nodes added at runtime (see {@link NodeTags}).
 */
class NodeBlockTagsProvider extends BlockTagsProvider {
    NodeBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, ResourceNodes.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        for (NodeType type : NodeType.values()) {
            NodeTypeData data = NodeTypeData.of(type);
            for (NodeVariant variant : NodeVariant.values()) {
                Block block = ResourceNodes.nodes().get(type, variant).get();
                // Nodes for other mods' ores only exist when such a mod is loaded.
                boolean required = type.isBuiltin();
                add(this.tag(BlockTags.MINEABLE_WITH_PICKAXE), block, required);
                if (data.toolTier() != null) {
                    add(this.tag(data.toolTier()), block, required);
                }
            }
        }
        NodeTags.INCLUDED_IN.forEach((tag, added) -> this.tag(tag).addOptionalTag(added));
    }

    private static void add(TagAppender<Block, Block> tag, Block block, boolean required) {
        if (required) {
            tag.add(block);
        } else {
            tag.addOptional(block);
        }
    }
}
