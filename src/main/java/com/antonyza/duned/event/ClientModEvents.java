package com.antonyza.duned.event;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.particle.ModParticles;
import com.antonyza.duned.particle.SpiceParticle;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DunedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void registerItemDecorators(RegisterItemDecorationsEvent event) {
        //event.register(ModItems.SPICE_MELANGE_FRESH.get(), new SpiceItemDecorator());
    }

    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.FRESH_SPICE.get(), SpiceParticle.Provider::new);
        event.registerSpriteSet(ModParticles.OXIDIZED_SPICE.get(), SpiceParticle.Provider::new);
    }

}
