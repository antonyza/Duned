package com.antonyza.duned.features.general.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;
import org.jetbrains.annotations.NotNull;

public class SpiceParticle extends TextureSheetParticle {

    public static final int LIFETIME_BASE_TICKS = 40;

    protected SpiceParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        super(level, x, y, z);
        this.lifetime = LIFETIME_BASE_TICKS + this.random.nextInt(20);

        // speed
        this.xd = xSpeed;
        this.yd = ySpeed;
        this.zd = zSpeed;

        // physics
        this.hasPhysics = false;
        this.gravity = 3.0E-6F;
        this.friction = 0.95F;

        // size
        float size = this.random.nextBoolean() ? 0.04F : 0.065F;
        this.quadSize = size;
        this.setSize(size, size);

        // angle
        this.roll = this.random.nextFloat() * ((float)Math.PI * 2F); // random angle
        this.oRoll = this.roll;
    }

    @Override
    public void tick() {
        super.tick();

        // fade
        int fadeDuration = LIFETIME_BASE_TICKS;
        int ticksRemaining = this.lifetime - this.age;
        if (ticksRemaining <= fadeDuration) {
            this.alpha = (float) ticksRemaining / (float) fadeDuration;
        }
    }



    @Override
    public int getLightColor(float partialTicks) {
        return LightTexture.pack(10, 0);
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet spriteSet;
        public Provider(SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        public Particle createParticle(@NotNull SimpleParticleType type, @NotNull ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            SpiceParticle particle = new SpiceParticle(level, x, y, z, xSpeed, ySpeed, zSpeed);
            particle.pickSprite(this.spriteSet);
            return particle;
        }
    }
}
