package com.antonyza.duned.registry;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.stillsuit.menu.StillsuitUpgraderMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenuTypes {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, DunedMod.MOD_ID);

    public static final RegistryObject<MenuType<StillsuitUpgraderMenu>> STILLSUIT_UPGRADER_MENU =
            MENUS.register("stillsuit_upgrader_menu", () -> IForgeMenuType.create(StillsuitUpgraderMenu::new));

    public static void register(IEventBus bus) {
        MENUS.register(bus);
    }
}
