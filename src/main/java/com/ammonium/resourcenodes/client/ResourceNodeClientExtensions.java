package com.ammonium.resourcenodes.client;

import org.jspecify.annotations.Nullable;

import com.ammonium.resourcenodes.block.ResourceNodeBlock;

import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;

/** Gives resource nodes redstone ore style dust particles while a player is mining them. */
public class ResourceNodeClientExtensions implements IClientBlockExtensions {
    /** Chance per tick of mining that a burst of particles is spawned. */
    private static final float PARTICLE_CHANCE = 0.35F;
    /** Distance from the block center to just outside a face, matching redstone ore. */
    private static final double FACE_OFFSET = 0.5625;

    @Override
    public boolean addHitEffects(BlockState state, Level level, @Nullable HitResult target, ParticleEngine manager) {
        if (state.getBlock() instanceof ResourceNodeBlock node
                && !ResourceNodeBlock.isEmptied(state)
                && target instanceof BlockHitResult blockHit
                && level.getRandom().nextFloat() < PARTICLE_CHANCE) {
            spawnDust(level, blockHit.getBlockPos(), new DustParticleOptions(node.getNodeType().color(), 1.0F));
        }
        // Keep the vanilla block crack particles as well.
        return false;
    }

    /** Spawns one dust particle on every face of the block that is not covered by a solid block. */
    private static void spawnDust(Level level, BlockPos pos, DustParticleOptions dust) {
        RandomSource random = level.getRandom();
        for (Direction direction : Direction.values()) {
            if (level.getBlockState(pos.relative(direction)).isSolidRender()) {
                continue;
            }
            Direction.Axis axis = direction.getAxis();
            double dx = axis == Direction.Axis.X ? 0.5 + FACE_OFFSET * direction.getStepX() : random.nextFloat();
            double dy = axis == Direction.Axis.Y ? 0.5 + FACE_OFFSET * direction.getStepY() : random.nextFloat();
            double dz = axis == Direction.Axis.Z ? 0.5 + FACE_OFFSET * direction.getStepZ() : random.nextFloat();
            level.addParticle(dust, pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz, 0.0, 0.0, 0.0);
        }
    }
}
