package com.antonyza.duned;

import com.antonyza.duned.config.DunedClientConfig;
import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.effect.ModEffects;
import com.antonyza.duned.item.ModBlocks;
import com.antonyza.duned.item.ModCreativeTabs;
import com.antonyza.duned.item.ModFluids;
import com.antonyza.duned.item.ModItems;
import net.minecraftforge.fml.ModLoadingContext;
import com.antonyza.duned.network.ModMessages;
import com.mojang.logging.LogUtils;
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

// The value here should match an entry in the META-INF/mods.toml file
@Mod(DunedMod.MOD_ID)
public class DunedMod
{
    public static final String MOD_ID = "duned";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DunedMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        MinecraftForge.EVENT_BUS.register(this);

        modEventBus.addListener(this::commonSetup);

        // Mods
        ModEffects.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModFluids.register(modEventBus);
        ModCreativeTabs.register(modEventBus);

        // Plugins
        GeckoLib.initialize();

        // Configs
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, DunedConfig.SPEC, "duned/duned-common.toml");
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, DunedClientConfig.SPEC, "duned/duned-client.toml");
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ModGameRules.register();
            ModMessages.register();
        });
    }


    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("Duned Mod Server Starting...");
    }
}