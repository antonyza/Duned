package com.antonyza.duned.worldgen;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.spice.worldgen.SpiceVeinConfiguration;
import com.antonyza.duned.features.spice.worldgen.SpiceVeinFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, DunedMod.MOD_ID);

    public static final RegistryObject<Feature<SpiceVeinConfiguration>> SPICE_VEIN =
            FEATURES.register("spice_vein", () -> new SpiceVeinFeature(SpiceVeinConfiguration.CODEC));

    public static void register(IEventBus bus) {
        FEATURES.register(bus);
    }
}
