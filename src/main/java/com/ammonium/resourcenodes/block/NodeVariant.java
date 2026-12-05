package com.ammonium.resourcenodes.block;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

/** The stone a node is embedded in. Properties match the vanilla ores of the same stone. */
public enum NodeVariant {
    STONE("", MapColor.STONE, SoundType.STONE, 3.0F),
    DEEPSLATE("deepslate_", MapColor.DEEPSLATE, SoundType.DEEPSLATE, 4.5F);

    private static final float EXPLOSION_RESISTANCE = 3.0F;

    private final String prefix;
    private final MapColor mapColor;
    private final SoundType sound;
    private final float hardness;

    NodeVariant(String prefix, MapColor mapColor, SoundType sound, float hardness) {
        this.prefix = prefix;
        this.mapColor = mapColor;
        this.sound = sound;
        this.hardness = hardness;
    }

    /** Prefix of every registry path in this variant, such as {@code deepslate_}. */
    public String prefix() {
        return this.prefix;
    }

    /** The registry path of the node of the given type in this variant, such as {@code deepslate_iron_node}. */
    public String blockId(NodeType type) {
        return this.prefix + type.getSerializedName() + "_node";
    }

    public BlockBehaviour.Properties applyTo(BlockBehaviour.Properties properties) {
        return properties
                .mapColor(this.mapColor)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .sound(this.sound)
                .requiresCorrectToolForDrops()
                .strength(this.hardness, EXPLOSION_RESISTANCE);
    }
}
