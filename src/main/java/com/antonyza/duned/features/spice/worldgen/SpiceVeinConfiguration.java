package com.antonyza.duned.features.spice.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;

// minOffset and maxOffset define the Y level the underground (fresh) spice vein spawns relative to the surface (oxidized) vein
public record SpiceVeinConfiguration(OreConfiguration surfaceConfig, OreConfiguration undergroundConfig, int minOffset, int maxOffset) implements FeatureConfiguration {
    public static final Codec<SpiceVeinConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            OreConfiguration.CODEC.fieldOf("surface_config").forGetter(SpiceVeinConfiguration::surfaceConfig),
            OreConfiguration.CODEC.fieldOf("underground_config").forGetter(SpiceVeinConfiguration::undergroundConfig),
            Codec.INT.fieldOf("min_offset").forGetter(SpiceVeinConfiguration::minOffset),
            Codec.INT.fieldOf("max_offset").forGetter(SpiceVeinConfiguration::maxOffset)
    ).apply(instance, SpiceVeinConfiguration::new));
}
