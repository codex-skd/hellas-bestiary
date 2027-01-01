package com.skd.hellasbestiary.client.particle;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/**
 * The head of a gorgon in front of the camera, drawn by the {@link GorgonParticleGroup}.
 */
public class GorgonParticle extends Particle {
    public static final ParticleRenderType RENDER_TYPE = new ParticleRenderType(HellasBestiary.MOD_ID + ":gorgon", "HBG");

    public GorgonParticle(ClientLevel level, double posX, double posY, double posZ, double motX, double motY, double motZ) {
        super(level, posX, posY, posZ, motX, motY, motZ);
        this.gravity = 0.0F;
        this.age = 0;
        this.lifetime = 78;
    }

    @Override
    public ParticleRenderType getGroup() {
        return RENDER_TYPE;
    }

    public float getAgeInTicks(final float partialTick) {
        return this.age + partialTick;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType typeIn, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
            return new GorgonParticle(level, x, y, z, xSpeed, ySpeed, zSpeed);
        }
    }
}
