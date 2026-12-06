package com.ammonium.resourcenodes.datagen;

import java.util.Set;

import com.ammonium.resourcenodes.ResourceNodes;
import com.ammonium.resourcenodes.block.NodeType;
import com.ammonium.resourcenodes.block.NodeVariant;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.registries.DeferredBlock;

/**
 * Loot tables for every node. Inactive and full nodes both drop the counts in {@link NodeTypeData},
 * with Fortune, and never the block itself.
 */
class NodeLootSubProvider extends BlockLootSubProvider {
    NodeLootSubProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        for (NodeType type : NodeType.BUILTIN) {
            for (NodeVariant variant : NodeVariant.values()) {
                Block block = ResourceNodes.nodes().get(type, variant).get();
                this.add(block, this.createNodeDrops(block, NodeTypeData.of(type)));
            }
        }
    }

    private LootTable.Builder createNodeDrops(Block block, NodeTypeData data) {
        Holder<Enchantment> fortune = this.registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
        LootPoolSingletonContainer.Builder<?> entry = LootItem.lootTableItem(data.drop());
        if (data.minCount() != 1.0F || data.maxCount() != 1.0F) {
            entry.apply(SetItemCountFunction.setCount(UniformGenerator.between(data.minCount(), data.maxCount())));
        }
        entry.apply(data.uniformBonus() ? ApplyBonusCount.addUniformBonusCount(fortune) : ApplyBonusCount.addOreBonusCount(fortune));
        return LootTable.lootTable().withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .add(this.applyExplosionDecay(block, entry)));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return NodeType.BUILTIN.stream().flatMap(type -> ResourceNodes.nodes().blocks(type).stream()).<Block>map(DeferredBlock::get).toList();
    }
}
