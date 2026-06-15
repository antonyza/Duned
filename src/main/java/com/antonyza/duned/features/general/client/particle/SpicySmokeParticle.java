package com.antonyza.duned.features.general.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import org.jetbrains.annotations.NotNull;

public class SpicySmokeParticle extends CampfireSmokeParticle {

    public SpicySmokeParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, boolean signal){
        super(level, x, y, z, xSpeed, ySpeed, zSpeed, signal);
        // Black
        this.rCol = 0.24f;
        this.gCol = 0.23f;
        this.bCol = 0.24f;
    }

    public static class CosyProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public CosyProvider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(@NotNull SimpleParticleType type, @NotNull ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            SpicySmokeParticle particle = new SpicySmokeParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, false);
            particle.setAlpha(0.9F);
            particle.pickSprite(this.sprites);
            return particle;
        }
    }

    public static class SignalProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public SignalProvider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(@NotNull SimpleParticleType type, @NotNull ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            SpicySmokeParticle particle = new SpicySmokeParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, true);
            particle.setAlpha(0.95F);
            particle.pickSprite(this.sprites);
            return particle;
        }
    }
}
