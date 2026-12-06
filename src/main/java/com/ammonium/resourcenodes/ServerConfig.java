package com.ammonium.resourcenodes;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server settings. NeoForge sends these to every client that joins, so client-side
 * code (such as the scanner tool's search) uses the server's values.
 */
public final class ServerConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue SCANNER_RADIUS = BUILDER
            .comment("How far, in blocks, the scanner tool searches for node deposits. Only chunks loaded on the player's client are searched.")
            .defineInRange("scannerRadius", 64, 8, 160);

    public static final ModConfigSpec.IntValue SCANNER_MARKER_DURATION = BUILDER
            .comment("How long, in seconds, the scanner tool's locator bar markers stay visible.")
            .defineInRange("scannerMarkerDuration", 30, 1, 600);

    public static final ModConfigSpec.IntValue SCANNER_WAYPOINT_DISTANCE = BUILDER
            .comment("While a scanner marker is active, deposits within this many blocks also get an on-screen waypoint at their position. 0 turns waypoints off.")
            .defineInRange("scannerWaypointDistance", 16, 0, 64);

    public static final ModConfigSpec.IntValue SCANNER_COOLDOWN = BUILDER
            .comment("Cooldown, in seconds, between uses of the scanner tool.")
            .defineInRange("scannerCooldown", 10, 0, 600);

    public static final ModConfigSpec.DoubleValue NODE_DROP_MULTIPLIER = BUILDER
            .comment("Multiplies how many items every resource node drops when mined, applied after Fortune. Fractions are rounded up or down at random, so 1.5 drops 1.5 times as much on average.")
            .defineInRange("nodeDropMultiplier", 3.0, 0.0, 16.0);

    static final ModConfigSpec SPEC = BUILDER.build();

    private ServerConfig() {
    }
}
