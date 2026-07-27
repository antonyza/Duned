package com.antonyza.duned.registry;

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
                        output.accept(ModBlocks.SPICE_SAND_FRESH.get());
                        output.accept(ModBlocks.WAXED_SPICE_SAND_FRESH.get());
                        output.accept(ModItems.SPICE_MELANGE_OXIDIZED.get());
                        output.accept(ModBlocks.SPICE_SAND_OXIDIZED.get());
                        output.accept(ModBlocks.WAXED_SPICE_SAND_OXIDIZED.get());
                        output.accept(ModItems.SPICY_STEW_FRESH.get());
                        output.accept(ModItems.PURIFIED_WATER_BOTTLE.get());
                        output.accept(ModBlocks.SPICY_CAMPFIRE.get());
                        output.accept(ModBlocks.BOILING_POT.get());
                        output.accept(ModItems.STILLSUIT_HELMET.get());
                        output.accept(ModItems.STILLSUIT_CHESTPLATE.get());
                        output.accept(ModItems.STILLSUIT_LEGGINGS.get());
                        output.accept(ModItems.STILLSUIT_BOOTS.get());
                        output.accept(ModItems.STILLSUIT_SMITHING_TEMPLATE.get());
                        output.accept(ModBlocks.STILLSUIT_UPGRADER.get());
                        output.accept(ModItems.STILLSUIT_UPGRADE_TEMPLATE.get());
                        output.accept(ModItems.STILLSUIT_UPGRADE_PERCENTAGE_IRON.get());
                        output.accept(ModItems.STILLSUIT_UPGRADE_PERCENTAGE_GOLD.get());
                        output.accept(ModItems.STILLSUIT_UPGRADE_PERCENTAGE_DIAMOND.get());
                        output.accept(ModItems.STILLSUIT_UPGRADE_PERCENTAGE_NETHERITE.get());
                        output.accept(ModItems.STILLSUIT_UPGRADE_WATER_CAPACITY_IRON.get());
                        output.accept(ModItems.STILLSUIT_UPGRADE_WATER_CAPACITY_GOLD.get());
                        output.accept(ModItems.STILLSUIT_UPGRADE_WATER_CAPACITY_DIAMOND.get());
                        output.accept(ModItems.STILLSUIT_UPGRADE_WATER_CAPACITY_NETHERITE.get());
                        output.accept(ModItems.STILLSUIT_UPGRADE_TIME_REDUCTION_IRON.get());
                        output.accept(ModItems.STILLSUIT_UPGRADE_TIME_REDUCTION_GOLD.get());
                        output.accept(ModItems.STILLSUIT_UPGRADE_TIME_REDUCTION_DIAMOND.get());
                        output.accept(ModItems.STILLSUIT_UPGRADE_TIME_REDUCTION_NETHERITE.get());
                        output.accept(ModItems.STILLSUIT_UPGRADE_BONUS_QUENCH_PERCENTAGE.get());
                        output.accept(ModItems.STILLSUIT_ATTACHMENT_STILLTUBE.get());
                        output.accept(ModItems.STILLSUIT_ATTACHMENT_STILLHOOD.get());
                        output.accept(ModItems.STILLSUIT_ATTACHMENT_HEATSINK.get());
                        output.accept(ModItems.STILLSUIT_ATTACHMENT_WATER_FILTER.get());
                        output.accept(ModItems.STILLSUIT_ATTACHMENT_STILLAID.get());
                        output.accept(ModItems.STILLSUIT_ATTACHMENT_STILLPADS.get());
                        output.accept(ModItems.STILLSUIT_ATTACHMENT_CRAMPONS.get());
                        output.accept(ModItems.STILLSUIT_ATTACHMENT_KINETIC_SOLES.get());
                        output.accept(ModBlocks.BASIN_CONTROLLER.get());
                        output.accept(ModBlocks.BASIN_PORT.get());
                        output.accept(ModBlocks.BASIN_VALVE.get());
                        output.accept(ModBlocks.SOLAR_PANEL.get());
                        output.accept(ModItems.SOLAR_WAND.get());
                        output.accept(ModItems.SPICE_MASS.get());
                        output.accept(ModItems.SWEAT_BUCKET.get());
                    })
                    .build());

    public static void register(IEventBus bus) {
        CREATIVE_MODE_TABS.register(bus);
    }
}