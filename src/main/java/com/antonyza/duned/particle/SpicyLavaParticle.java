package com.antonyza.duned.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import org.jetbrains.annotations.NotNull;

public class SpicyLavaParticle extends LavaParticle {


    public SpicyLavaParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
        this.rCol = 1.0f;
        this.gCol = 1.0f;
        this.bCol = 1.0f;
    }

//    @Override
//    public @NotNull ParticleRenderType getRenderType() {
//        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
//    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public Provider(SpriteSet sprites) {
            this.sprite = sprites;
        }

        public Particle createParticle(@NotNull SimpleParticleType type, @NotNull ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            SpicyLavaParticle particle = new SpicyLavaParticle(level, x, y, z);
            particle.pickSprite(this.sprite);
            return particle;
        }
    }
}
