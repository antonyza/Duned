package com.antonyza.duned.features.thirst.client;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.registry.ModFluids;
import com.antonyza.duned.plugin.appleskin.ThirstAppleskinHUDPlugin;
import com.antonyza.duned.plugin.appleskin.ThirstAppleskinTooltipPlugin;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = DunedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void registerGuiOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.FOOD_LEVEL.id(), "thirst", ThirstHudOverlay.HUD_THIRST);
    }

    @SubscribeEvent
    public static void registerTooltip(RegisterClientTooltipComponentFactoriesEvent event) {
        if (ModList.get().isLoaded("appleskin")) {
            ThirstAppleskinTooltipPlugin.register(event);
        }
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        if (ModList.get().isLoaded("appleskin")){
            ThirstAppleskinTooltipPlugin.init();
            ThirstAppleskinHUDPlugin.init();
        }

        ItemBlockRenderTypes.setRenderLayer(ModFluids.SWEAT_SOURCE.get(), RenderType.translucent());
        ItemBlockRenderTypes.setRenderLayer(ModFluids.SWEAT_FLOWING.get(), RenderType.translucent());
    }
}
