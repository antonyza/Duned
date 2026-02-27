package com.antonyza.duned.event.campfire;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.block.entity.ModBlockEntities;
import com.antonyza.duned.block.renderer.CampfirePotBlockEntityRenderer;
import com.antonyza.duned.particle.ModParticles;
import com.antonyza.duned.particle.SpicyLavaParticle;
import com.antonyza.duned.particle.SpicySmokeParticle;
import com.antonyza.duned.particle.SteamParticle;
import net.minecraft.client.renderer.blockentity.CampfireRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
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
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.SPICY_CAMPFIRE_BE.get(), CampfireRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SPICY_CAMPFIRE_POT_BE.get(), CampfirePotBlockEntityRenderer::new);
    }
}
