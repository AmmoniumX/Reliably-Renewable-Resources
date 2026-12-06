package com.ammonium.resourcenodes.client;

import com.ammonium.resourcenodes.ResourceNodes;
import com.ammonium.resourcenodes.block.NodeType;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.waypoints.WaypointStyleAsset;
import net.minecraft.world.waypoints.WaypointStyleAssets;

/**
 * Names of the locator bar icons for each {@link NodeType}. Datagen generates the icons from a
 * template, one sprite per size, and a waypoint style per type that picks a size by distance.
 */
public final class NodeIcons {
    /** Number of icon sizes, from largest (closest) to smallest (furthest). */
    public static final int SIZES = 4;
    /** Closer than this, markers use the largest icon. */
    public static final int NEAR_DISTANCE = 24;
    /** From this distance on, markers use the smallest icon. */
    public static final int FAR_DISTANCE = 128;

    private NodeIcons() {
    }

    /** The waypoint style of the type's markers, such as {@code reliablyrenewable:iron_node}. */
    public static ResourceKey<WaypointStyleAsset> style(NodeType type) {
        return ResourceKey.create(WaypointStyleAssets.ROOT_ID, Identifier.fromNamespaceAndPath(ResourceNodes.MODID, type.getSerializedName() + "_node"));
    }

    /** The sprite name, as listed in a waypoint style, of one icon size, such as {@code reliablyrenewable:iron_node_0}. */
    public static Identifier sprite(NodeType type, int size) {
        return Identifier.fromNamespaceAndPath(ResourceNodes.MODID, type.getSerializedName() + "_node_" + size);
    }

    /** The full GUI sprite location of one icon size, for drawing it directly. */
    public static Identifier spriteLocation(NodeType type, int size) {
        return sprite(type, size).withPrefix("hud/locator_bar_dot/");
    }
}
