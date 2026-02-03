package com.antonyza.duned.event;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.client.KeyBinding;
import com.antonyza.duned.client.ThirstHudOverlay;
import com.antonyza.duned.item.ModFluids;
import com.antonyza.duned.item.ModItems;
import com.antonyza.duned.plugin.appleskin.ThirstAppleskinHUDPlugin;
import com.antonyza.duned.plugin.appleskin.ThirstAppleskinTooltipPlugin;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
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

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(KeyBinding.OPEN_STILLSUIT_DIAGNOSTIC);
    }


    @SubscribeEvent
    public static void registerItemDecorators(RegisterItemDecorationsEvent event) {
        //event.register(ModItems.SPICE_MELANGE_FRESH.get(), new SpiceItemDecorator());
    }

}
