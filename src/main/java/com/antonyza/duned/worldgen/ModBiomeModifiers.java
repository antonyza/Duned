package com.antonyza.duned.worldgen;

import com.antonyza.duned.DunedMod;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ForgeBiomeModifiers;
import net.minecraftforge.registries.ForgeRegistries;

public class ModBiomeModifiers {
    public static final ResourceKey<BiomeModifier> ADD_SPICE_SAND = registerKey("add_spice_sand");

    public static void bootstrap(BootstapContext<BiomeModifier> context) {
        var placedFeatures = context.lookup(Registries.PLACED_FEATURE);
        var biomes = context.lookup(Registries.BIOME);

        // add spice to desert biomes only
        context.register(ADD_SPICE_SAND, new ForgeBiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(Tags.Biomes.IS_DESERT),
                HolderSet.direct(
                        placedFeatures.getOrThrow(ModPlacedFeatures.SPICE_SAND_OXIDIZED_SMALL_PLACED),
                        placedFeatures.getOrThrow(ModPlacedFeatures.SPICE_SAND_OXIDIZED_LARGE_PLACED),
                        placedFeatures.getOrThrow(ModPlacedFeatures.SPICE_SAND_FRESH_PLACED)
                ),
                GenerationStep.Decoration.UNDERGROUND_ORES
        ));
    }

    private static ResourceKey<BiomeModifier> registerKey(String name) {
        return ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, name));
    }
}
