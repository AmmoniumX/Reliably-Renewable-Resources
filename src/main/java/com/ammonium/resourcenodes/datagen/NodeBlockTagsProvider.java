package com.ammonium.resourcenodes.datagen;

import java.util.concurrent.CompletableFuture;

import com.ammonium.resourcenodes.ResourceNodes;
import com.ammonium.resourcenodes.block.NodeType;
import com.ammonium.resourcenodes.block.NodeVariant;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;

/** Makes every node mineable with a pickaxe of the same tier as its vanilla ore. */
class NodeBlockTagsProvider extends BlockTagsProvider {
    NodeBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, ResourceNodes.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        for (NodeType type : NodeType.values()) {
            NodeTypeData data = NodeTypeData.of(type);
            for (NodeVariant variant : NodeVariant.values()) {
                Block block = ResourceNodes.NODES.get(type, variant).get();
                this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(block);
                if (data.toolTier() != null) {
                    this.tag(data.toolTier()).add(block);
                }
            }
        }
    }
}
