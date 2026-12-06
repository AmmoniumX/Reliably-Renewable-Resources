package com.ammonium.resourcenodes.client;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

import javax.imageio.ImageIO;

/**
 * Paints the locator bar icons of a node type from the templates in
 * {@code assets/reliablyrenewable/templates/locator_bar_dot/node_<size>.png}. Used by datagen for the
 * built-in types and at runtime for types added by KubeJS scripts.
 * <p>
 * In a template, pure green pixels (no red or blue) mark the ore patches: each becomes the type's
 * color, darkened by how far its green is below full brightness. Every other pixel is copied as-is.
 */
public final class NodeIconImages {
    private static final String TEMPLATE_PATH = "/assets/reliablyrenewable/templates/locator_bar_dot/node_%d.png";

    private NodeIconImages() {
    }

    /** The PNG bytes of one icon size (see {@link NodeIcons#SIZES}) in the given RGB color. */
    public static byte[] iconPng(int size, int color) {
        return toPng(recolor(readTemplate(size), color));
    }

    private static BufferedImage readTemplate(int size) {
        String path = TEMPLATE_PATH.formatted(size);
        try (InputStream stream = NodeIconImages.class.getResourceAsStream(path)) {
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
}
