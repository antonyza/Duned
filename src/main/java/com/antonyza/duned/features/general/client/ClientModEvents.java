package com.antonyza.duned.features.general.client;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.general.client.particle.SpiceParticle;
import com.antonyza.duned.features.general.client.particle.SpicyLavaParticle;
import com.antonyza.duned.features.general.client.particle.SpicySmokeParticle;
import com.antonyza.duned.features.general.client.particle.SteamParticle;
import com.antonyza.duned.registry.ModParticles;
import net.minecraft.client.particle.BubblePopParticle;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DunedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.SPICY_LAVA.get(), SpicyLavaParticle.Provider::new);
        event.registerSpriteSet(ModParticles.SPICY_SMOKE.get(), SpicySmokeParticle.CosyProvider::new);
        event.registerSpriteSet(ModParticles.SPICY_SMOKE_SIGNAL.get(), SpicySmokeParticle.SignalProvider::new);
        event.registerSpriteSet(ModParticles.STEAM.get(), SteamParticle.Provider::new);
        event.registerSpriteSet(ModParticles.SPICY_STEAM.get(), SteamParticle.Provider::new);
        event.registerSpriteSet(ModParticles.SPICE_RESIN_BUBBLE_POP.get(), BubblePopParticle.Provider::new);
        event.registerSpriteSet(ModParticles.SPICE_ESSENCE_BUBBLE_POP.get(), BubblePopParticle.Provider::new);

        event.registerSpriteSet(ModParticles.FRESH_SPICE.get(), SpiceParticle.Provider::new);
        event.registerSpriteSet(ModParticles.OXIDIZED_SPICE.get(), SpiceParticle.Provider::new);
    }

//    @SubscribeEvent
//    public static void registerItemDecorators(RegisterItemDecorationsEvent event) {
//        event.register(ModItems.SPICE_MELANGE_FRESH.get(), new SpiceItemDecorator());
//    }
}
