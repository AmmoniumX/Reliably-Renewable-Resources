package com.ammonium.resourcenodes.compat.kubejs;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;

/** The {@code ReliablyRenewableEvents} script events. */
public final class ReliablyRenewableEvents {
    public static final EventGroup GROUP = EventGroup.of("ReliablyRenewableEvents");

    /** Startup scripts: adds node types (blocks, items, drops, textures). See {@link RegisterNodesKubeEvent}. */
    public static final EventHandler REGISTER_NODES = GROUP.startup("registerNodes", () -> RegisterNodesKubeEvent.class);

    /** Server scripts: adds, changes and removes node deposits in world generation. See {@link DepositsKubeEvent}. */
    public static final EventHandler DEPOSITS = GROUP.server("deposits", () -> DepositsKubeEvent.class);

    private ReliablyRenewableEvents() {
    }
}
