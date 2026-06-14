package com.antonyza.duned.worldgen;

import com.antonyza.duned.DunedMod;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;

import java.util.List;

public class ModPlacedFeatures {

    public static final ResourceKey<PlacedFeature> COMBINED_SPICE_VEIN_LARGE_PLACED = registerKey("combined_spice_vein_placed");
    public static final ResourceKey<PlacedFeature> OXIDIZED_SPICE_VEIN_SMALL_PLACED = registerKey("oxidized_spice_vein_small_placed");

    public static void bootstrap(BootstapContext<PlacedFeature> context) {
        var configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        // large oxidized spice on surface with fresh spice below
        register(context, COMBINED_SPICE_VEIN_LARGE_PLACED,
                configuredFeatures.getOrThrow(ModConfiguredFeatures.COMBINED_SPICE_VEIN_LARGE_KEY),
                ModOrePlacement.rareOrePlacement(60, PlacementUtils.HEIGHTMAP_WORLD_SURFACE) // 1 in 60 chunks
        );

        // small oxidized spice vein on surface only
        register(context, OXIDIZED_SPICE_VEIN_SMALL_PLACED,
                configuredFeatures.getOrThrow(ModConfiguredFeatures.OXIDIZED_SPICE_VEIN_SMALL_KEY),
                ModOrePlacement.rareOrePlacement(15, PlacementUtils.HEIGHTMAP_WORLD_SURFACE) // 1 in 15 chunks
        );
    }


    private static ResourceKey<PlacedFeature> registerKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, name));
    }


    private static void register(BootstapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key, Holder<ConfiguredFeature<?, ?>> configuration, List<PlacementModifier> modifiers) {
        context.register(key, new PlacedFeature(configuration, List.copyOf(modifiers)));
    }
}
