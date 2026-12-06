package com.ammonium.resourcenodes.compat.kubejs;

import java.util.LinkedHashMap;
import java.util.Map;

import com.ammonium.resourcenodes.block.NodeType;

import dev.latvian.mods.kubejs.event.KubeEvent;

/**
 * {@code ReliablyRenewableEvents.registerNodes}, a startup script event that adds node types. Each
 * type gets a stone and a deepslate node block and item, a loot table, tool tags, models and
 * scanner icons. Where the new nodes generate is set separately, in the server script event
 * {@code ReliablyRenewableEvents.deposits} (see {@link DepositsKubeEvent}).
 *
 * <pre>{@code
 * ReliablyRenewableEvents.registerNodes(event => {
 *     event.create('osmium').color(0x9FB7C9).drop('mekanism:raw_osmium')
 * })
 * }</pre>
 *
 * Changes need a full game restart: the blocks are registered once, at startup.
 */
public class RegisterNodesKubeEvent implements KubeEvent {
    private final Map<String, NodeBuilder> builders = new LinkedHashMap<>();

    /**
     * Starts a new node type. The name may only use a-z, 0-9 and _, and becomes part of the block
     * ids: {@code 'osmium'} adds {@code reliablyrenewable:osmium_node} and {@code reliablyrenewable:deepslate_osmium_node}.
     */
    public NodeBuilder create(String name) {
        if (!NodeType.isValidName(name)) {
            throw new IllegalArgumentException("Invalid node name '" + name + "': use only a-z, 0-9 and _");
        }
        if (NodeType.byName(name).isPresent() || this.builders.containsKey(name)) {
            throw new IllegalArgumentException("Node '" + name + "' already exists");
        }
        NodeBuilder builder = new NodeBuilder(name);
        this.builders.put(name, builder);
        return builder;
    }

    Iterable<NodeBuilder> builders() {
        return this.builders.values();
    }
}
