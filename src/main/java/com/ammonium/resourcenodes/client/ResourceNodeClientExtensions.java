package com.ammonium.resourcenodes.client;

import org.jspecify.annotations.Nullable;

import com.ammonium.resourcenodes.block.NodeParticles;
import com.ammonium.resourcenodes.block.ResourceNodeBlock;

import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;

/** Gives resource nodes redstone ore style dust particles while a player is mining them. */
public class ResourceNodeClientExtensions implements IClientBlockExtensions {
    /** Chance per tick of mining that a burst of particles is spawned. */
    private static final float PARTICLE_CHANCE = 0.35F;

    @Override
    public boolean addHitEffects(BlockState state, Level level, @Nullable HitResult target, ParticleEngine manager) {
        if (state.getBlock() instanceof ResourceNodeBlock node
                && !ResourceNodeBlock.isEmptied(state)
                && target instanceof BlockHitResult blockHit
                && level.getRandom().nextFloat() < PARTICLE_CHANCE) {
            DustParticleOptions dust = NodeParticles.dust(node.getNodeType());
            NodeParticles.forEachFacePoint(level, blockHit.getBlockPos(), level.getRandom(), 1,
                    point -> level.addParticle(dust, point.x, point.y, point.z, 0.0, 0.0, 0.0));
        }
        // Keep the vanilla block crack particles as well.
        return false;
    }
}
