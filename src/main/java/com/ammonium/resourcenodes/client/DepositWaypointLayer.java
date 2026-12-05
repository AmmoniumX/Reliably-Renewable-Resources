package com.ammonium.resourcenodes.client;

import org.joml.Vector3fc;

import com.ammonium.resourcenodes.ServerConfig;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.gui.GuiLayer;

/**
 * Draws an on-screen waypoint over every scanned deposit that is close to the player: the
 * deposit's colored locator dot at its position on screen, with the distance below it. Shown
 * through walls, for deposits with an active scanner marker within the configured distance.
 */
public class DepositWaypointLayer implements GuiLayer {
    private static final Identifier DOT_SPRITE = Identifier.withDefaultNamespace("hud/locator_bar_dot/default_0");
    private static final int DOT_SIZE = 9;
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    /** Points closer to the camera plane than this are not drawn, to avoid huge jumps near the edge of view. */
    private static final double MIN_DEPTH = 0.1;

    @Override
    public void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        int maxDistance = ServerConfig.SCANNER_WAYPOINT_DISTANCE.get();
        if (maxDistance <= 0 || minecraft.options.hideGui || minecraft.level == null) {
            return;
        }
        Camera camera = minecraft.gameRenderer.getMainCamera();
        Vec3 cameraPos = camera.position();
        double halfHeight = graphics.guiHeight() / 2.0;
        double halfWidth = graphics.guiWidth() / 2.0;
        double scale = halfHeight / Math.tan(Math.toRadians(camera.getFov()) / 2.0);

        for (DepositScanner.Deposit deposit : DepositMarkers.activeDeposits()) {
            Vec3 offset = Vec3.atCenterOf(deposit.center()).subtract(cameraPos);
            double distance = offset.length();
            if (distance > maxDistance) {
                continue;
            }
            double depth = dot(offset, camera.forwardVector());
            if (depth < MIN_DEPTH) {
                continue;
            }
            int x = (int) Math.round(halfWidth - dot(offset, camera.leftVector()) / depth * scale);
            int y = (int) Math.round(halfHeight - dot(offset, camera.upVector()) / depth * scale);

            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, DOT_SPRITE, x - DOT_SIZE / 2, y - DOT_SIZE / 2, DOT_SIZE, DOT_SIZE,
                    ARGB.opaque(deposit.type().color()));
            graphics.centeredText(minecraft.font, Math.round(distance) + "m", x, y + DOT_SIZE / 2 + 2, TEXT_COLOR);
        }
    }

    private static double dot(Vec3 vector, Vector3fc direction) {
        return vector.x * direction.x() + vector.y * direction.y() + vector.z * direction.z();
    }
}
