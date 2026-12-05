package com.ammonium.resourcenodes;

import java.util.List;

import com.ammonium.resourcenodes.compat.ModNode;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Settings read while the game starts, before the node blocks are registered. They decide which
 * blocks exist, so clients and servers must use the same values.
 */
public final class StartupConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.ConfigValue<List<? extends String>> DISABLED_MOD_NODES = BUILDER
            .comment("Node types for other mods' ores not to add, even when the mod is loaded. For an ore several "
                    + "loaded mods have, the next mod's type is added instead. Possible values: "
                    + String.join(", ", ModNode.ALL.stream().map(ModNode::name).toList()))
            .defineListAllowEmpty("disabledModNodes", List.of(), () -> "",
                    name -> name instanceof String string && ModNode.byName(string).isPresent());

    static final ModConfigSpec SPEC = BUILDER.build();

    private StartupConfig() {
    }
}
