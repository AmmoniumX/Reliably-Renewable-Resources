package com.ammonium.resourcenodes.datagen;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import javax.imageio.ImageIO;

import com.ammonium.resourcenodes.block.NodeType;
import com.ammonium.resourcenodes.client.NodeIcons;
import com.google.common.hash.Hashing;

import net.minecraft.client.resources.WaypointStyle;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;

/**
 * Generates the locator bar icons for every {@link NodeType} from the templates in
 * {@code assets/resourcenodes/templates/locator_bar_dot/node_<size>.png}, plus a waypoint style
 * per type that uses them (see {@link NodeIcons}).
 * <p>
 * In a template, pure green pixels (no red or blue) mark the ore patches: each becomes the type's
 * color, darkened by how far its green is below full brightness. Every other pixel is copied as-is.
 */
class NodeIconProvider implements DataProvider {
    private static final String TEMPLATE_PATH = "/assets/resourcenodes/templates/locator_bar_dot/node_%d.png";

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
            BufferedImage template = readTemplate(size);
            for (NodeType type : NodeType.values()) {
                byte[] png = toPng(recolor(template, type.color()));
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

    private static BufferedImage readTemplate(int size) {
        String path = TEMPLATE_PATH.formatted(size);
        try (InputStream stream = NodeIconProvider.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalStateException("Missing locator bar icon template " + path);
            }
            return ImageIO.read(stream);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static BufferedImage recolor(BufferedImage template, int color) {
        BufferedImage image = new BufferedImage(template.getWidth(), template.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < template.getHeight(); y++) {
            for (int x = 0; x < template.getWidth(); x++) {
                int argb = template.getRGB(x, y);
                int red = (argb >> 16) & 0xFF;
                int green = (argb >> 8) & 0xFF;
                int blue = argb & 0xFF;
                if (red == 0 && blue == 0 && green > 0) {
                    float shade = green / 255.0F;
                    int alpha = argb & 0xFF000000;
                    argb = alpha
                            | Math.round(((color >> 16) & 0xFF) * shade) << 16
                            | Math.round(((color >> 8) & 0xFF) * shade) << 8
                            | Math.round((color & 0xFF) * shade);
                }
                image.setRGB(x, y, argb);
            }
        }
        return image;
    }

    private static byte[] toPng(BufferedImage image) {
        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", bytes);
            return bytes.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public String getName() {
        return "Node Locator Bar Icons";
    }
}
