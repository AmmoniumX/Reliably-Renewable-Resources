package com.ammonium.resourcenodes.datagen;

import java.util.Set;

import com.ammonium.resourcenodes.ResourceNodes;
import com.ammonium.resourcenodes.block.NodeState;
import com.ammonium.resourcenodes.block.NodeType;
import com.ammonium.resourcenodes.block.NodeVariant;
import com.ammonium.resourcenodes.block.ResourceNodeBlock;
import com.ammonium.resourcenodes.compat.NodeTypeCondition;

import net.minecraft.advancements.criterion.StatePropertiesPredicate;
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
import net.minecraft.world.level.storage.loot.entries.TagEntry;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.registries.DeferredBlock;

/**
 * Loot tables for every node. A full node drops what the vanilla ore drops without Silk Touch, or
 * for another mod's ore, one item of the ore's common raw material or gem tag.
 * An inactive node drops between {@link ResourceNodeBlock#INACTIVE_MIN_DROP_MULTIPLIER}x the minimum
 * and {@link ResourceNodeBlock#INACTIVE_MAX_DROP_MULTIPLIER}x the maximum of that. Fortune applies to both.
 */
class NodeLootSubProvider extends BlockLootSubProvider {
    NodeLootSubProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        for (NodeType type : NodeType.values()) {
            for (NodeVariant variant : NodeVariant.values()) {
                Block block = ResourceNodes.nodes().get(type, variant).get();
                LootTable.Builder table = this.createNodeDrops(block, NodeTypeData.of(type));
                if (!type.isBuiltin()) {
                    // The block, and any item of the drop tag, only exist while the type does.
                    table.withCondition(new NodeTypeCondition(type.getSerializedName()));
                }
                this.add(block, table);
            }
        }
    }

    private LootTable.Builder createNodeDrops(Block block, NodeTypeData data) {
        LootPoolSingletonContainer.Builder<?> inactive = this.dropEntry(block, data,
                data.minCount() * ResourceNodeBlock.INACTIVE_MIN_DROP_MULTIPLIER, data.maxCount() * ResourceNodeBlock.INACTIVE_MAX_DROP_MULTIPLIER);
        inactive.when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(ResourceNodeBlock.NODE_STATE, NodeState.INACTIVE)));
        LootPoolSingletonContainer.Builder<?> full = this.dropEntry(block, data, data.minCount(), data.maxCount());

        return LootTable.lootTable().withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .add(inactive.otherwise(full)));
    }

    private LootPoolSingletonContainer.Builder<?> dropEntry(Block block, NodeTypeData data, float min, float max) {
        Holder<Enchantment> fortune = this.registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
        // A tag drops one of its items, picked at random if several mods add one.
        LootPoolSingletonContainer.Builder<?> entry = data.drop().map(LootItem::lootTableItem, TagEntry::expandTag);
        if (min != 1.0F || max != 1.0F) {
            entry.apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)));
        }
        entry.apply(data.uniformBonus() ? ApplyBonusCount.addUniformBonusCount(fortune) : ApplyBonusCount.addOreBonusCount(fortune));
        return this.applyExplosionDecay(block, entry);
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ResourceNodes.nodes().blocks().stream().<Block>map(DeferredBlock::get).toList();
    }
}
