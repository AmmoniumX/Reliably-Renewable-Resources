package com.ammonium.resourcenodes.compat.kubejs;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

import com.ammonium.resourcenodes.block.NodeType;

import dev.latvian.mods.kubejs.event.KubeEvent;

/**
 * {@code ReliablyRenewableEvents.deposits}, a server script event that adds, replaces and removes where
 * nodes generate. Works for built-in node types and for types added in
 * {@code ReliablyRenewableEvents.registerNodes}.
 *
 * <pre>{@code
 * ReliablyRenewableEvents.deposits(event => {
 *     event.pocket('osmium', pocket => pocket.rarity(32).height(-24, 56).nodes(4, 7))
 *     event.boulder('osmium', boulder => boulder.rarity(96))
 *     event.removeBoulder('iron')
 *     event.remove('coal')
 * })
 * }</pre>
 *
 * A type has at most one pocket and one boulder deposit: setting one replaces the existing one,
 * and the last call for a type and kind wins. World generation settings are read when a world
 * loads, so changes apply after rejoining (not on {@code /reload}), and only to chunks generated
 * from then on.
 */
public class DepositsKubeEvent implements KubeEvent {
    /** Per kind of deposit, the changed types: settings to generate with, or empty to remove the deposit. */
    private final Map<DepositKind, Map<NodeType, Optional<DepositBuilder<?>>>> changes = new EnumMap<>(DepositKind.class);

    /** Sets the type's underground pocket deposit, with the default settings. */
    public void pocket(String type) {
        this.pocket(type, pocket -> {
        });
    }

    /** Sets the type's underground pocket deposit, replacing the existing one, if any. */
    public void pocket(String type, Consumer<DepositBuilder.Pocket> settings) {
        DepositBuilder.Pocket pocket = new DepositBuilder.Pocket();
        settings.accept(pocket);
        this.set(DepositKind.POCKET, type, Optional.of(pocket));
    }

    /** Sets the type's surface boulder deposit, with the default settings. */
    public void boulder(String type) {
        this.boulder(type, boulder -> {
        });
    }

    /** Sets the type's surface boulder deposit, replacing the existing one, if any. */
    public void boulder(String type, Consumer<DepositBuilder.Boulder> settings) {
        DepositBuilder.Boulder boulder = new DepositBuilder.Boulder();
        settings.accept(boulder);
        this.set(DepositKind.BOULDER, type, Optional.of(boulder));
    }

    /** Stops the type's nodes from generating at all. */
    public void remove(String type) {
        this.removePocket(type);
        this.removeBoulder(type);
    }

    /** Stops the type's underground pockets from generating. */
    public void removePocket(String type) {
        this.set(DepositKind.POCKET, type, Optional.empty());
    }

    /** Stops the type's surface boulders from generating. */
    public void removeBoulder(String type) {
        this.set(DepositKind.BOULDER, type, Optional.empty());
    }

    private void set(DepositKind kind, String typeName, Optional<DepositBuilder<?>> deposit) {
        NodeType type = NodeType.byName(typeName)
                .orElseThrow(() -> new IllegalArgumentException("Unknown node type '" + typeName + "'. Node types are: " + NodeType.values()));
        this.changes.computeIfAbsent(kind, k -> new LinkedHashMap<>()).put(type, deposit);
    }

    Map<DepositKind, Map<NodeType, Optional<DepositBuilder<?>>>> changes() {
        return this.changes;
    }
}
