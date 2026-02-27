package com.antonyza.duned.event.boiling_pot;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.block.BoilingPotBlock;
import com.antonyza.duned.block.ModBlocks;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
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

}
