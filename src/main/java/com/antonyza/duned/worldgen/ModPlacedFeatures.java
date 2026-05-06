package com.antonyza.duned.worldgen;

import com.antonyza.duned.DunedMod;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;

import java.util.List;

public class ModPlacedFeatures {

    public static final ResourceKey<PlacedFeature> SPICE_SAND_OXIDIZED_SMALL_PLACED = registerKey("spice_sand_oxidized_small_placed");
    public static final ResourceKey<PlacedFeature> SPICE_SAND_OXIDIZED_LARGE_PLACED = registerKey("spice_sand_oxidized_largee_placed");
    public static final ResourceKey<PlacedFeature> SPICE_SAND_FRESH_PLACED = registerKey("spice_sand_fresh_placed");


    public static void bootstrap(BootstapContext<PlacedFeature> context) {
        var configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        // oxidized spice on surface
        register(context, SPICE_SAND_OXIDIZED_SMALL_PLACED,
                configuredFeatures.getOrThrow(ModConfiguredFeatures.SPICE_SAND_OXIDIZED_SMALL_KEY),
                ModOrePlacement.rareOrePlacement(10, PlacementUtils.HEIGHTMAP_WORLD_SURFACE) // 1 in 10 chunks
        );

        register(context, SPICE_SAND_OXIDIZED_LARGE_PLACED,
                configuredFeatures.getOrThrow(ModConfiguredFeatures.SPICE_SAND_OXIDIZED_LARGE_KEY),
                ModOrePlacement.rareOrePlacement(50, PlacementUtils.HEIGHTMAP_WORLD_SURFACE) // 1 in 50 chunks
        );



        // fresh spice underground in sandstone
        register(context, SPICE_SAND_FRESH_PLACED,
                configuredFeatures.getOrThrow(ModConfiguredFeatures.SPICE_SAND_FRESH_KEY),
                ModOrePlacement.commonOrePlacement(3, HeightRangePlacement.uniform( // spawn 3 times per chunk
                        VerticalAnchor.absolute(40), VerticalAnchor.absolute(70) // Y level 40 -> 70
                ))
        );
    }


    private static ResourceKey<PlacedFeature> registerKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, name));
    }


    private static void register(BootstapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key, Holder<ConfiguredFeature<?, ?>> configuration, List<PlacementModifier> modifiers) {
        context.register(key, new PlacedFeature(configuration, List.copyOf(modifiers)));
    }
}
