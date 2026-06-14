package com.antonyza.duned;

import com.antonyza.duned.block.entity.ModBlockEntities;
import com.antonyza.duned.block.ModBlocks;
import com.antonyza.duned.client.screen.StillsuitUpgraderScreen;
import com.antonyza.duned.config.Drinkables;
import com.antonyza.duned.config.DunedClientConfig;
import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.effect.ModEffects;
import com.antonyza.duned.item.ModCreativeTabs;
import com.antonyza.duned.item.ModFluids;
import com.antonyza.duned.item.ModItems;
import com.antonyza.duned.menu.ModMenuTypes;
import com.antonyza.duned.menu.StillsuitUpgraderMenu;
import com.antonyza.duned.network.ModMessages;
import com.antonyza.duned.particle.ModParticles;
import com.antonyza.duned.recipe.ModRecipes;
import com.antonyza.duned.worldgen.ModFeatures;
import com.mojang.logging.LogUtils;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import software.bernie.geckolib.GeckoLib;
import org.slf4j.Logger;

@Mod(DunedMod.MOD_ID)
public class DunedMod
{
    public static final String MOD_ID = "duned";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DunedMod(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();
        MinecraftForge.EVENT_BUS.register(this);

        modEventBus.addListener(this::commonSetup);

        // Mods
        ModEffects.register(modEventBus);
        ModParticles.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        ModRecipes.register(modEventBus);
        ModFluids.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModFeatures.register(modEventBus);

        // Plugins
        GeckoLib.initialize();

        // Configs
        context.registerConfig(ModConfig.Type.COMMON, DunedConfig.SPEC, "duned/duned-common.toml");
        context.registerConfig(ModConfig.Type.COMMON, Drinkables.SPEC, "duned/drinkables.toml");
        context.registerConfig(ModConfig.Type.CLIENT, DunedClientConfig.SPEC, "duned/duned-client.toml");
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ModMessages.register();
            MenuScreens.<StillsuitUpgraderMenu, StillsuitUpgraderScreen>register(
                    ModMenuTypes.STILLSUIT_UPGRADER_MENU.get(),
                    StillsuitUpgraderScreen::new);
        });
    }


    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("Duned Mod Server Starting...");
    }
}