package com.antonyza.duned.worldgen;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.block.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.data.worldgen.features.FeatureUtils;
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

    public static final ResourceKey<ConfiguredFeature<?, ?>> SPICE_SAND_OXIDIZED_SMALL_KEY = registerKey("spice_sand_oxidized_small");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SPICE_SAND_OXIDIZED_LARGE_KEY = registerKey("spice_sand_oxidized_large");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SPICE_SAND_FRESH_KEY = registerKey("spice_sand_fresh");

    public static void bootstrap(BootstapContext<ConfiguredFeature<?, ?>> context) {
        // oxidized spice replaces sand
        RuleTest sandReplace = new BlockMatchTest(Blocks.SAND);
        List<OreConfiguration.TargetBlockState> oxidizedTargets = List.of(
                OreConfiguration.target(sandReplace, ModBlocks.SPICE_SAND_OXIDIZED.get().defaultBlockState())
        );

        // fresh spice replaces sandstone
        RuleTest sandstoneReplace = new BlockMatchTest(Blocks.SANDSTONE);
        List<OreConfiguration.TargetBlockState> freshTargets = List.of(
                OreConfiguration.target(sandstoneReplace, ModBlocks.SPICE_SAND_FRESH.get().defaultBlockState())
        );


        register(context, SPICE_SAND_OXIDIZED_SMALL_KEY, Feature.ORE, new OreConfiguration(oxidizedTargets, 24));
        register(context, SPICE_SAND_OXIDIZED_LARGE_KEY, Feature.ORE, new OreConfiguration(oxidizedTargets, 64));
        register(context, SPICE_SAND_FRESH_KEY, Feature.ORE, new OreConfiguration(freshTargets, 12));
    }




    private static ResourceKey<ConfiguredFeature<?, ?>> registerKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, name));
    }

    private static <FC extends FeatureConfiguration, F extends Feature<FC>> void register(BootstapContext<ConfiguredFeature<?, ?>> context, ResourceKey<ConfiguredFeature<?, ?>> key, F feature, FC configuration) {
        context.register(key, new ConfiguredFeature<>(feature, configuration));
    }
}
