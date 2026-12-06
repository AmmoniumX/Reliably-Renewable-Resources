package com.ammonium.resourcenodes.compat.kubejs;

import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;

/**
 * KubeJS integration, listed in {@code kubejs.plugins.txt}. Adds the {@code ReliablyRenewableEvents}
 * script events ({@link ReliablyRenewableEvents}) and generates the resources of script-defined nodes
 * and deposits into KubeJS's virtual packs.
 */
public class ResourceNodesKubeJSPlugin implements KubeJSPlugin {
    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(ReliablyRenewableEvents.GROUP);
    }

    /** Runs on every server data load, after the server scripts are loaded. */
    @Override
    public void generateData(KubeDataGenerator generator) {
        AddedNodeResources.generateData(generator);
        DepositResources.generate(generator);
    }

    @Override
    public void generateAssets(KubeAssetGenerator generator) {
        AddedNodeResources.generateAssets(generator);
    }

    @Override
    public void generateLang(LangKubeEvent event) {
        AddedNodeResources.generateLang(event);
    }
}
