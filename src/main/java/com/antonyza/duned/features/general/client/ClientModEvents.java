package com.antonyza.duned.features.general.client;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.general.client.particle.SpiceParticle;
import com.antonyza.duned.features.general.client.particle.SpicyLavaParticle;
import com.antonyza.duned.features.general.client.particle.SpicySmokeParticle;
import com.antonyza.duned.features.general.client.particle.SteamParticle;
import com.antonyza.duned.registry.ModBlockEntities;
import com.antonyza.duned.registry.ModParticles;
import com.antonyza.duned.features.general.block.BoilingPotBlock;
import com.antonyza.duned.registry.ModBlocks;
import com.antonyza.duned.features.general.block.renderer.CampfirePotBlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.CampfireRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = DunedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void registerColorHandlers(RegisterColorHandlersEvent.Block event) {
        event.register((state, view, pos, tintIndex) -> {
            // tint the water part (index 0)
            if (tintIndex == 0 && view != null && pos != null) {
                if (state.getValue(BoilingPotBlock.BOILED)){
                    return BoilingPotBlock.BOILED_WATER_COLOR;
                }else{
                    return BoilingPotBlock.UNBOILED_WATER_COLOR;
                }
            }
            return -1; // No tint
        }, ModBlocks.BOILING_POT.get());
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> {
            if (tintIndex == 0) {
                if (stack.hasTag() && stack.getTag() != null && stack.getTag().getBoolean("boiled")) {
                    return BoilingPotBlock.BOILED_WATER_COLOR;
                }else{
                    return BoilingPotBlock.UNBOILED_WATER_COLOR;
                }
            }
            return -1;
        }, ModBlocks.BOILING_POT.get());
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(ModBlocks.BOILING_POT.get().asItem(),
                    ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "water_level"),
                    (stack, level, entity, seed) -> {
                        if (stack.hasTag() && stack.getTag() != null && stack.getTag().contains("waterLevel")) {
                            return (float) stack.getTag().getInt("waterLevel");
                        }
                        return 0.0F; // default
                    });
        });
    }


    @SubscribeEvent
    public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.SPICY_LAVA.get(), SpicyLavaParticle.Provider::new);
        event.registerSpriteSet(ModParticles.SPICY_SMOKE.get(), SpicySmokeParticle.CosyProvider::new);
        event.registerSpriteSet(ModParticles.SPICY_SMOKE_SIGNAL.get(), SpicySmokeParticle.SignalProvider::new);
        event.registerSpriteSet(ModParticles.STEAM.get(), SteamParticle.Provider::new);

        event.registerSpriteSet(ModParticles.FRESH_SPICE.get(), SpiceParticle.Provider::new);
        event.registerSpriteSet(ModParticles.OXIDIZED_SPICE.get(), SpiceParticle.Provider::new);
    }

//    @SubscribeEvent
//    public static void registerItemDecorators(RegisterItemDecorationsEvent event) {
//        event.register(ModItems.SPICE_MELANGE_FRESH.get(), new SpiceItemDecorator());
//    }


    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.SPICY_CAMPFIRE_BE.get(), CampfireRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SPICY_CAMPFIRE_POT_BE.get(), CampfirePotBlockEntityRenderer::new);
    }
}
