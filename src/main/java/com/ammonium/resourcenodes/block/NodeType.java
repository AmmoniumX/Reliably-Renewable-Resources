package com.ammonium.resourcenodes.block;

import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;

/**
 * The resource a node produces. Each type is registered once per {@link NodeVariant}, as
 * {@code <variant prefix><type>_node}. Drops live in the blocks' loot tables.
 */
public enum NodeType implements StringRepresentable {
    COAL("coal", 0x2B2B2B),
    IRON("iron", 0xD8AF93),
    COPPER("copper", 0xE0734D),
    GOLD("gold", 0xFCEE4B),
    REDSTONE("redstone", 0xFF0000),
    EMERALD("emerald", 0x17DD62),
    LAPIS("lapis", 0x2D5BC4),
    DIAMOND("diamond", 0x5DECF5);

    public static final Codec<NodeType> CODEC = StringRepresentable.fromEnum(NodeType::values);

    private final String name;
    private final int particleColor;

    NodeType(String name, int particleColor) {
        this.name = name;
        this.particleColor = particleColor;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    /** RGB color of the dust particles given off while a node of this type is being mined. */
    public int particleColor() {
        return this.particleColor;
    }
}
