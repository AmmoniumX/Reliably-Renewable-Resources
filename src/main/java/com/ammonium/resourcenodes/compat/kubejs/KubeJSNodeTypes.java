package com.ammonium.resourcenodes.compat.kubejs;

import com.ammonium.resourcenodes.ResourceNodes;

import dev.latvian.mods.kubejs.script.ScriptType;

/**
 * Entry point from the mod into the KubeJS integration. Only called when KubeJS is loaded, so the
 * rest of the mod never loads KubeJS classes without it.
 */
public final class KubeJSNodeTypes {
    private KubeJSNodeTypes() {
    }

    /** Posts {@code ReliablyRenewableEvents.registerNodes} to the startup scripts and registers the node types they create. */
    public static void register() {
        RegisterNodesKubeEvent event = new RegisterNodesKubeEvent();
        if (ReliablyRenewableEvents.REGISTER_NODES.hasListeners()) {
            ReliablyRenewableEvents.REGISTER_NODES.post(ScriptType.STARTUP, event);
        }
        for (NodeBuilder builder : event.builders()) {
            try {
                AddedNode.add(builder.build());
            } catch (IllegalArgumentException e) {
                ScriptType.STARTUP.console.error("Resource node '" + builder.name() + "' was not added: " + e.getMessage());
            }
        }
        if (!AddedNode.all().isEmpty()) {
            ResourceNodes.LOGGER.info("Added {} node types from KubeJS scripts", AddedNode.all().size());
        }
    }
}
