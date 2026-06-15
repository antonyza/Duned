package com.antonyza.duned.worldgen;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.registry.ModBlocks;
import com.antonyza.duned.features.spice.worldgen.SpiceVeinConfiguration;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;

import java.util.List;

public class ModConfiguredFeatures {

    public static final ResourceKey<ConfiguredFeature<?, ?>> COMBINED_SPICE_VEIN_LARGE_KEY = registerKey("combined_spice_vein");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OXIDIZED_SPICE_VEIN_SMALL_KEY = registerKey("oxidized_spice_vein_small");

    public static void bootstrap(BootstapContext<ConfiguredFeature<?, ?>> context) {
        RuleTest sandReplace = new BlockMatchTest(Blocks.SAND);
        RuleTest sandstoneReplace = new BlockMatchTest(Blocks.SANDSTONE);

        // large oxidized spice surface vein with fresh spice below
        register(context, COMBINED_SPICE_VEIN_LARGE_KEY, ModFeatures.SPICE_VEIN.get(), new SpiceVeinConfiguration(
                new OreConfiguration(List.of(OreConfiguration.target(sandReplace, ModBlocks.SPICE_SAND_OXIDIZED.get().defaultBlockState())), 64),
                new OreConfiguration(List.of(OreConfiguration.target(sandstoneReplace, ModBlocks.SPICE_SAND_FRESH.get().defaultBlockState())), 16),
                7,  // Minimum blocks below the surface height to spawn the fresh spice
                14  // Maximum blocks below the surface height to spawn the fresh spice
        ));

        // small oxidized spice surface vein
        register(context, OXIDIZED_SPICE_VEIN_SMALL_KEY, Feature.ORE, new OreConfiguration(
                List.of(OreConfiguration.target(sandReplace, ModBlocks.SPICE_SAND_OXIDIZED.get().defaultBlockState())),
                18
        ));
    }




    private static ResourceKey<ConfiguredFeature<?, ?>> registerKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, name));
    }

    private static <FC extends FeatureConfiguration, F extends Feature<FC>> void register(BootstapContext<ConfiguredFeature<?, ?>> context, ResourceKey<ConfiguredFeature<?, ?>> key, F feature, FC configuration) {
        context.register(key, new ConfiguredFeature<>(feature, configuration));
    }
}
