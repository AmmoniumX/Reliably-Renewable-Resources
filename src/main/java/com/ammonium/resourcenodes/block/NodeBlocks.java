package com.ammonium.resourcenodes.block;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.item.BlockItem;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers a node block and its item for every {@link NodeType} in every {@link NodeVariant}.
 * Created once all node types are known, see {@link com.ammonium.resourcenodes.ResourceNodes#nodes()}.
 */
public final class NodeBlocks {
    private final Map<NodeType, Map<NodeVariant, DeferredBlock<ResourceNodeBlock>>> blocks = new LinkedHashMap<>();
    private final List<DeferredBlock<ResourceNodeBlock>> allBlocks = new ArrayList<>();
    private final List<DeferredItem<BlockItem>> allItems = new ArrayList<>();

    private NodeBlocks() {
    }

    public static NodeBlocks register(DeferredRegister.Blocks blockRegister, DeferredRegister.Items itemRegister) {
        NodeBlocks nodes = new NodeBlocks();
        for (NodeType type : NodeType.values()) {
            Map<NodeVariant, DeferredBlock<ResourceNodeBlock>> variants = new EnumMap<>(NodeVariant.class);
            for (NodeVariant variant : NodeVariant.values()) {
                String id = variant.blockId(type);
                DeferredBlock<ResourceNodeBlock> block = blockRegister.registerBlock(id, p -> new ResourceNodeBlock(type, p), p -> variant.applyTo(p, type));
                variants.put(variant, block);
                nodes.allBlocks.add(block);
                nodes.allItems.add(itemRegister.registerSimpleBlockItem(id, block));
            }
            nodes.blocks.put(type, variants);
        }
        return nodes;
    }

    public DeferredBlock<ResourceNodeBlock> get(NodeType type, NodeVariant variant) {
        return this.blocks.get(type).get(variant);
    }

    /** The type's node blocks, one per {@link NodeVariant}, in {@link NodeVariant} order. */
    public List<DeferredBlock<ResourceNodeBlock>> blocks(NodeType type) {
        return List.copyOf(this.blocks.get(type).values());
    }

    /** Every node block, grouped by type in {@link NodeType#values()} order with variants in {@link NodeVariant} order. */
    public List<DeferredBlock<ResourceNodeBlock>> blocks() {
        return Collections.unmodifiableList(this.allBlocks);
    }

    /** Every node item, in the same order as {@link #blocks()}. */
    public List<DeferredItem<BlockItem>> items() {
        return Collections.unmodifiableList(this.allItems);
    }
}
