package com.ammonium.resourcenodes.datagen;

import java.util.List;
import java.util.Set;

import com.ammonium.resourcenodes.ResourceNodes;

import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

/**
 * Registers the data providers. Run {@code ./gradlew runData} to write their output to
 * {@code src/generated/resources}.
 */
@EventBusSubscriber(modid = ResourceNodes.MODID, value = Dist.CLIENT)
public final class DataGenerators {
    private DataGenerators() {
    }

    @SubscribeEvent
    static void gatherData(GatherDataEvent.Client event) {
        // Registered first so the providers below can look up the generated worldgen entries.
        event.createDatapackRegistryObjects(NodeWorldgen.registrySetBuilder(), NodeWorldgen.conditions());
        event.createProvider(NodeModelProvider::new);
        event.createProvider(NodeIconProvider::new);
        event.createProvider(EnglishLanguageProvider::new);
        event.createProvider(NodeBlockTagsProvider::new);
        event.createProvider((output, lookupProvider) -> new LootTableProvider(output, Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(NodeLootSubProvider::new, LootContextParamSets.BLOCK)), lookupProvider));
    }
}
