package com.antonyza.duned.item;

import com.antonyza.duned.DunedMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DunedMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> DUNED_TAB = CREATIVE_MODE_TABS.register("duned_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.SPICE_MELANGE_FRESH.get()))
                    .title(Component.translatable("creativetab.duned_tab"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(ModItems.SPICE_MELANGE_FRESH.get());
                        output.accept(ModItems.SPICE_MELANGE_OXIDIZED.get());
                        output.accept(ModItems.STILLSUIT_HELMET.get());
                        output.accept(ModItems.STILLSUIT_CHESTPLATE.get());
                        output.accept(ModItems.STILLSUIT_LEGGINGS.get());
                        output.accept(ModItems.STILLSUIT_BOOTS.get());
                    })
                    .build());

    public static void register(IEventBus bus) {
        CREATIVE_MODE_TABS.register(bus);
    }
}