package com.ammonium.resourcenodes.block;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

/**
 * The stone a node is embedded in. Its look and sound match the vanilla ores of the same stone,
 * while its hardness comes from the {@link NodeType}.
 */
public enum NodeVariant {
    STONE("", MapColor.STONE, SoundType.STONE),
    DEEPSLATE("deepslate_", MapColor.DEEPSLATE, SoundType.DEEPSLATE);

    private static final float EXPLOSION_RESISTANCE = 3.0F;

    private final String prefix;
    private final MapColor mapColor;
    private final SoundType sound;

    NodeVariant(String prefix, MapColor mapColor, SoundType sound) {
        this.prefix = prefix;
        this.mapColor = mapColor;
        this.sound = sound;
    }

    /** Prefix of every registry path in this variant, such as {@code deepslate_}. */
    public String prefix() {
        return this.prefix;
    }

    /** The registry path of the node of the given type in this variant, such as {@code deepslate_iron_node}. */
    public String blockId(NodeType type) {
        return this.prefix + type.getSerializedName() + "_node";
    }

    /** Sets up the block properties of the type's node in this variant. */
    public BlockBehaviour.Properties applyTo(BlockBehaviour.Properties properties, NodeType type) {
        return properties
                .mapColor(this.mapColor)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .sound(this.sound)
                .requiresCorrectToolForDrops()
                .strength(type.hardness(), EXPLOSION_RESISTANCE);
    }
}
