package com.antonyza.duned.features.spice.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;


public class SpiceVeinFeature extends Feature<SpiceVeinConfiguration> {
    public SpiceVeinFeature(Codec<SpiceVeinConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<SpiceVeinConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        SpiceVeinConfiguration config = context.config();

        // surface (oxidized) spice vein
        BlockPos surfacePos = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, origin);
        boolean generatedSurface = Feature.ORE.place(new FeaturePlaceContext<>(
                context.topFeature(), level, context.chunkGenerator(), random, surfacePos, config.surfaceConfig()
        ));


        // underground (fresh) spice vein
        // relative offset below the surface
        int surfaceY = surfacePos.getY();
        int randomOffset = random.nextInt(config.maxOffset() - config.minOffset() + 1) + config.minOffset();
        int undergroundY = surfaceY - randomOffset;
        BlockPos undergroundPos = new BlockPos(origin.getX(), undergroundY, origin.getZ());
        boolean generatedUnderground = Feature.ORE.place(new FeaturePlaceContext<>(
                context.topFeature(), level, context.chunkGenerator(), random, undergroundPos, config.undergroundConfig()
        ));

        return generatedSurface || generatedUnderground;
    }
}
