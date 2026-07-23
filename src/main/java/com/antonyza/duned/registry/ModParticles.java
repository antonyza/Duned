package com.antonyza.duned.registry;

import com.antonyza.duned.DunedMod;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, DunedMod.MOD_ID);

    public static final RegistryObject<SimpleParticleType> FRESH_SPICE =
            PARTICLES.register("fresh_spice", () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> OXIDIZED_SPICE =
            PARTICLES.register("oxidized_spice", () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> SPICY_LAVA =
            PARTICLES.register("spicy_lava", () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> SPICY_SMOKE =
            PARTICLES.register("spicy_smoke", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> SPICY_SMOKE_SIGNAL =
            PARTICLES.register("spicy_smoke_signal", () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> STEAM =
            PARTICLES.register("steam", () -> new SimpleParticleType(true));

    public static final RegistryObject<SimpleParticleType> SPICY_STEAM =
            PARTICLES.register("spicy_steam", () -> new SimpleParticleType(true));

    public static final RegistryObject<SimpleParticleType> SPICE_RESIN_BUBBLE_POP =
            PARTICLES.register("spice_resin_bubble_pop", () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> SPICE_ESSENCE_BUBBLE_POP =
            PARTICLES.register("spice_essence_bubble_pop", () -> new SimpleParticleType(false));

    public static void register(IEventBus bus) {
        PARTICLES.register(bus);
    }
}
