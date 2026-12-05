package com.ammonium.resourcenodes.compat;

import com.ammonium.resourcenodes.block.NodeType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import net.neoforged.neoforge.common.conditions.ICondition;

/**
 * {@code resourcenodes:node_type}: true if a node type of the given name is registered. Guards
 * the data of node types that only exist in some setups, such as {@link ModNode} types, whose
 * loot tables and world generation entries would otherwise fail to load.
 */
public record NodeTypeCondition(String nodeType) implements ICondition {
    public static final MapCodec<NodeTypeCondition> CODEC = Codec.STRING.fieldOf("node_type").xmap(NodeTypeCondition::new, NodeTypeCondition::nodeType);

    @Override
    public boolean test(IContext context) {
        return NodeType.byName(this.nodeType).isPresent();
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
