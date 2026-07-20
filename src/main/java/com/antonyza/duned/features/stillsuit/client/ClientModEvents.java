package com.antonyza.duned.features.stillsuit.client;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.stillsuit.client.screen.StillsuitUpgraderScreen;
import com.antonyza.duned.registry.ModBlockEntities;
import com.antonyza.duned.features.stillsuit.block.renderer.StillsuitUpgraderBlockEntityRenderer;
import com.antonyza.duned.features.stillsuit.client.renderer.StillsuitTooltipRenderer;
import com.antonyza.duned.registry.ModMenuTypes;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = DunedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(KeyBinding.OPEN_STILLSUIT_DIAGNOSTIC);
    }

    @SubscribeEvent
    public static void registerTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(StillsuitTooltipData.class, StillsuitTooltipRenderer::new);
    }

    // STILLSUIT UPGRADER RENDERER
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.STILLSUIT_UPGRADER_BE.get(), StillsuitUpgraderBlockEntityRenderer::new);
    }


    // stillsuit upgrader screen
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(
                    ModMenuTypes.STILLSUIT_UPGRADER_MENU.get(),
                    StillsuitUpgraderScreen::new
            );
        });
    }
}
