package com.ammonium.resourcenodes.datagen;

import com.ammonium.resourcenodes.ResourceNodes;
import com.ammonium.resourcenodes.block.NodeState;
import com.ammonium.resourcenodes.block.NodeType;
import com.ammonium.resourcenodes.block.NodeVariant;
import com.ammonium.resourcenodes.block.ResourceNodeBlock;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * Block states, block models and item models. Each node uses its own texture
 * ({@code block/<node id>}) while inactive or full, and its variant's shared empty texture
 * ({@code block/<variant prefix>empty_node}) while emptied.
 */
class NodeModelProvider extends ModelProvider {
    NodeModelProvider(PackOutput output) {
        super(output, ResourceNodes.MODID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        for (NodeVariant variant : NodeVariant.values()) {
            Identifier emptyModel = cubeAll(blockModels, variant.prefix() + "empty_node");
            for (NodeType type : NodeType.BUILTIN) {
                Block block = ResourceNodes.nodes().get(type, variant).get();
                Identifier fullModel = cubeAll(blockModels, variant.blockId(type));
                MultiVariant full = BlockModelGenerators.plainVariant(fullModel);
                blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(
                        PropertyDispatch.initial(ResourceNodeBlock.NODE_STATE)
                                .select(NodeState.INACTIVE, full)
                                .select(NodeState.FULL, full)
                                .select(NodeState.EMPTIED, BlockModelGenerators.plainVariant(emptyModel))));
                blockModels.registerSimpleItemModel(block, fullModel);
            }
        }

        stickModel(itemModels, ResourceNodes.NODE_ACTIVATOR.get());
        stickModel(itemModels, ResourceNodes.SCANNER_TOOL.get());
    }

    /** Gives the item a handheld model with the vanilla stick texture, as a placeholder. */
    private static void stickModel(ItemModelGenerators itemModels, Item item) {
        Material stick = new Material(Identifier.withDefaultNamespace("item/stick"));
        itemModels.itemModelOutput.accept(item, ItemModelUtils.plainModel(
                ModelTemplates.FLAT_HANDHELD_ITEM.create(item, TextureMapping.layer0(stick), itemModels.modelOutput)));
    }

    /** Creates a {@code cube_all} block model named after, and textured with, {@code block/<path>}. */
    private static Identifier cubeAll(BlockModelGenerators blockModels, String path) {
        Identifier id = Identifier.fromNamespaceAndPath(ResourceNodes.MODID, "block/" + path);
        return ModelTemplates.CUBE_ALL.create(id, TextureMapping.cube(new Material(id)), blockModels.modelOutput);
    }
}
