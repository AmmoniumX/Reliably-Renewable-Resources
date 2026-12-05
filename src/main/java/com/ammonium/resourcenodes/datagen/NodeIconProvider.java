package com.ammonium.resourcenodes.datagen;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.ammonium.resourcenodes.block.NodeType;
import com.ammonium.resourcenodes.client.NodeIconImages;
import com.ammonium.resourcenodes.client.NodeIcons;
import com.google.common.hash.Hashing;

import net.minecraft.client.resources.WaypointStyle;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;

/**
 * Generates the locator bar icons for every built-in {@link NodeType} (see {@link NodeIconImages}),
 * plus a waypoint style per type that uses them (see {@link NodeIcons}).
 */
class NodeIconProvider implements DataProvider {
    private final PackOutput.PathProvider spritePaths;
    private final PackOutput.PathProvider stylePaths;

    NodeIconProvider(PackOutput output) {
        this.spritePaths = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "textures/gui/sprites/hud/locator_bar_dot");
        this.stylePaths = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "waypoint_style");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        List<CompletableFuture<?>> writes = new ArrayList<>();
        Map<Identifier, WaypointStyle> styles = new HashMap<>();
        for (int size = 0; size < NodeIcons.SIZES; size++) {
            for (NodeType type : NodeType.values()) {
                byte[] png = NodeIconImages.iconPng(size, type.color());
                Identifier sprite = NodeIcons.sprite(type, size);
                writes.add(CompletableFuture.runAsync(() -> write(cache, sprite, png)));
            }
        }
        for (NodeType type : NodeType.values()) {
            List<Identifier> sprites = new ArrayList<>();
            for (int size = 0; size < NodeIcons.SIZES; size++) {
                sprites.add(NodeIcons.sprite(type, size));
            }
            styles.put(NodeIcons.style(type).identifier(), new WaypointStyle(NodeIcons.NEAR_DISTANCE, NodeIcons.FAR_DISTANCE, sprites));
        }
        writes.add(DataProvider.saveAll(cache, WaypointStyle.CODEC, this.stylePaths::json, styles));
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    // SHA-1 is deprecated in Guava, but it is the hash the data generator's cache uses for every file.
    @SuppressWarnings("deprecation")
    private void write(CachedOutput cache, Identifier sprite, byte[] png) {
        try {
            cache.writeIfNeeded(this.spritePaths.file(sprite, "png"), png, Hashing.sha1().hashBytes(png));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public String getName() {
        return "Node Locator Bar Icons";
    }
}
