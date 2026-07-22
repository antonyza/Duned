package com.antonyza.duned.features.boilingpot.client;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.boilingpot.BoilingPotFluid;
import com.antonyza.duned.features.boilingpot.block.BoilingPotBlock;
import com.antonyza.duned.features.boilingpot.block.renderer.CampfirePotBlockEntityRenderer;
import com.antonyza.duned.features.general.client.particle.SpiceParticle;
import com.antonyza.duned.features.general.client.particle.SpicyLavaParticle;
import com.antonyza.duned.features.general.client.particle.SpicySmokeParticle;
import com.antonyza.duned.features.general.client.particle.SteamParticle;
import com.antonyza.duned.registry.ModBlockEntities;
import com.antonyza.duned.registry.ModBlocks;
import com.antonyza.duned.registry.ModParticles;
import net.minecraft.client.renderer.blockentity.CampfireRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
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
            // Read fluid color directly from the BlockState property
            if (tintIndex == 0 && state.hasProperty(BoilingPotBlock.FLUID)) {
                return state.getValue(BoilingPotBlock.FLUID).getHexColor();
            }
            return -1;
        }, ModBlocks.BOILING_POT.get());
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> {
            if (tintIndex == 0 && stack.hasTag() && stack.getTag() != null) {
                String fluidStr = stack.getTag().getString("fluid");
                for (BoilingPotFluid fluid : BoilingPotFluid.values()) {
                    if (fluid.getSerializedName().equals(fluidStr)) {
                        return fluid.getHexColor();
                    }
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
                        if (stack.hasTag() && stack.getTag() != null) {
                            return (float) stack.getTag().getInt("waterLevel"); // Returns 0, 1, 2 or 3
                        }
                        return 0.0F;
                    });
        });
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.SPICY_CAMPFIRE_BE.get(), CampfireRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SPICY_CAMPFIRE_POT_BE.get(), CampfirePotBlockEntityRenderer::new);
    }
}