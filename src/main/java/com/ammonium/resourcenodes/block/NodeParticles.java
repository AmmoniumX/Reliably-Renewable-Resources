package com.ammonium.resourcenodes.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The redstone ore style dust a node gives off, in its type's color, just outside each face of the
 * block that is not covered by a solid block.
 */
public final class NodeParticles {
    /** Distance from the block center to just outside a face, matching redstone ore. */
    private static final double FACE_OFFSET = 0.5625;

    private NodeParticles() {
    }

    public static DustParticleOptions dust(NodeType type) {
        return new DustParticleOptions(type.color(), 1.0F);
    }

    /** Picks {@code perFace} random points just outside every uncovered face of the block. */
    public static void forEachFacePoint(Level level, BlockPos pos, RandomSource random, int perFace, FacePointConsumer consumer) {
        for (Direction direction : Direction.values()) {
            if (level.getBlockState(pos.relative(direction)).isSolidRender()) {
                continue;
            }
            Direction.Axis axis = direction.getAxis();
            for (int i = 0; i < perFace; i++) {
                double dx = axis == Direction.Axis.X ? 0.5 + FACE_OFFSET * direction.getStepX() : random.nextFloat();
                double dy = axis == Direction.Axis.Y ? 0.5 + FACE_OFFSET * direction.getStepY() : random.nextFloat();
                double dz = axis == Direction.Axis.Z ? 0.5 + FACE_OFFSET * direction.getStepZ() : random.nextFloat();
                consumer.accept(new Vec3(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz));
            }
        }
    }

    @FunctionalInterface
    public interface FacePointConsumer {
        void accept(Vec3 point);
    }
}
