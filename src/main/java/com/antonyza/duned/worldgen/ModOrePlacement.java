package com.antonyza.duned.worldgen;

import net.minecraft.world.level.levelgen.placement.*;

import java.util.List;

public class ModOrePlacement {

    // base
    public static List<PlacementModifier> orePlacement(PlacementModifier countModifier, PlacementModifier heightModifier) {
        return List.of(
                countModifier,            // How many times to try placing it
                InSquarePlacement.spread(), // Spreads it horizontally within the chunk
                heightModifier,           // The Y-level restrictions
                BiomeFilter.biome()       // Ensures it only spawns if the biome matches
        );
    }

    // common
    public static List<PlacementModifier> commonOrePlacement(int count, PlacementModifier heightModifier) {
        return orePlacement(CountPlacement.of(count), heightModifier);
    }

    // rare
    public static List<PlacementModifier> rareOrePlacement(int chance, PlacementModifier heightModifier) {
        return orePlacement(RarityFilter.onAverageOnceEvery(chance), heightModifier);
    }
}
