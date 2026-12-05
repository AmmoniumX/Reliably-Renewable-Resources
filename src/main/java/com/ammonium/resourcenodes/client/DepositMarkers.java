package com.ammonium.resourcenodes.client;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.waypoints.ClientWaypointManager;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.waypoints.TrackedWaypoint;
import net.minecraft.world.waypoints.Waypoint;

/**
 * Scanner markers shown on the locator bar. The markers are added straight to the client's
 * waypoint list, so the server is not involved, and each one is removed when it expires.
 * <p>
 * Marking a deposit that already has a marker of the same type within
 * {@value #SAME_DEPOSIT_DISTANCE} blocks reuses that marker: it moves to the new position and its
 * expiry is pushed back, so rescanning never stacks duplicate markers.
 */
public final class DepositMarkers {
    private static final int SAME_DEPOSIT_DISTANCE = 10;

    private static final List<Marker> MARKERS = new ArrayList<>();
    /** The level the current markers belong to. Markers are dropped when the player changes level. */
    private static @Nullable ClientLevel markerLevel;

    private DepositMarkers() {
    }

    private static final class Marker {
        private final UUID id = UUID.randomUUID();
        private final DepositScanner.Deposit deposit;
        private BlockPos position;
        private long expiresAt;

        private Marker(DepositScanner.Deposit deposit, long expiresAt) {
            this.deposit = deposit;
            this.position = deposit.center();
            this.expiresAt = expiresAt;
        }

        private TrackedWaypoint waypoint() {
            Waypoint.Icon icon = new Waypoint.Icon();
            icon.style = NodeIcons.style(this.deposit.type());
            // The locator bar tints the icon with this color. The icons already carry the ore's color, so leave them as they are.
            icon.color = Optional.of(ARGB.opaque(0xFFFFFF));
            return TrackedWaypoint.setPosition(this.id, icon, this.position);
        }
    }

    /** Shows a marker for the deposit for the given number of ticks, or extends its existing marker. */
    public static void mark(DepositScanner.Deposit deposit, int durationTicks) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientWaypointManager waypoints = waypointManager(minecraft);
        if (waypoints == null || minecraft.level == null) {
            return;
        }
        if (minecraft.level != markerLevel) {
            clear();
            markerLevel = minecraft.level;
        }
        long expiresAt = minecraft.level.getGameTime() + durationTicks;
        long sameDepositDistanceSquared = (long) SAME_DEPOSIT_DISTANCE * SAME_DEPOSIT_DISTANCE;

        for (Marker marker : MARKERS) {
            if (marker.deposit.type() == deposit.type() && marker.position.distSqr(deposit.center()) <= sameDepositDistanceSquared) {
                marker.position = deposit.center();
                marker.expiresAt = Math.max(marker.expiresAt, expiresAt);
                waypoints.trackWaypoint(marker.waypoint());
                return;
            }
        }
        Marker marker = new Marker(deposit, expiresAt);
        MARKERS.add(marker);
        waypoints.trackWaypoint(marker.waypoint());
    }

    /** Removes expired markers, and all markers once the player is in a different level. Call every client tick. */
    public static void tick() {
        if (MARKERS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.level != markerLevel) {
            clear();
            return;
        }
        long now = minecraft.level.getGameTime();
        ClientWaypointManager waypoints = waypointManager(minecraft);
        Iterator<Marker> iterator = MARKERS.iterator();
        while (iterator.hasNext()) {
            Marker marker = iterator.next();
            if (now >= marker.expiresAt) {
                if (waypoints != null) {
                    waypoints.untrackWaypoint(TrackedWaypoint.empty(marker.id));
                }
                iterator.remove();
            }
        }
    }

    /** The deposits that currently have a marker, at their marker's position. */
    public static List<DepositScanner.Deposit> activeDeposits() {
        List<DepositScanner.Deposit> deposits = new ArrayList<>(MARKERS.size());
        for (Marker marker : MARKERS) {
            deposits.add(new DepositScanner.Deposit(marker.deposit.type(), marker.position));
        }
        return deposits;
    }

    /** Removes every marker from the locator bar. */
    public static void clear() {
        ClientWaypointManager waypoints = waypointManager(Minecraft.getInstance());
        if (waypoints != null) {
            for (Marker marker : MARKERS) {
                waypoints.untrackWaypoint(TrackedWaypoint.empty(marker.id));
            }
        }
        MARKERS.clear();
        markerLevel = null;
    }

    private static @Nullable ClientWaypointManager waypointManager(Minecraft minecraft) {
        return minecraft.getConnection() == null ? null : minecraft.getConnection().getWaypointManager();
    }
}
