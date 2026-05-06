package com.antonyza.duned.block;

import com.antonyza.duned.config.DunedClientConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class SpiceBlock extends FallingBlock {

    private final boolean isOxidized;
    private static final float freshParticlesChance = 0.10f;
    private static final float oxidizedParticlesChance = 0.05f;

    public SpiceBlock(boolean isOxidized, Properties properties) {
        super(properties);
        this.isOxidized = isOxidized;
    }

    public boolean isOxidized() {
        return isOxidized;
    }

    public boolean isFresh() {
        return !isOxidized;
    }

    @Override
    public void animateTick(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull RandomSource random) {
        super.animateTick(state, level, pos, random);

        if (!DunedClientConfig.SHOW_SPICE_SAND_PARTICLES.get()) return;

        float chance = random.nextFloat();
        if (isFresh() && chance < freshParticlesChance) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + 1.0D + (random.nextDouble() * 0.5D);
            double z = pos.getZ() + random.nextDouble();

            level.addParticle(ParticleTypes.PORTAL, x, y, z, 0.0D, 0.0D, 0.0D);
        } else if (isOxidized() && chance < oxidizedParticlesChance) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + 1.0D + (random.nextDouble() * 0.5D);
            double z = pos.getZ() + random.nextDouble();

            level.addParticle(ParticleTypes.CRIMSON_SPORE, x, y, z, 0.0D, -0.5D, 0.0D);
        }
    }

    @Override
    public boolean isRandomlyTicking(@NotNull BlockState state) {
        return isFresh();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void randomTick(@NotNull BlockState state, @NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull RandomSource random) {
        super.randomTick(state, level, pos, random);

        // oxidize a fresh spice sand roughly in a day when exposed to air
        if (isFresh() && isExposedToAir(level, pos)) {
            if (random.nextInt(18) == 0) {
                level.setBlock(pos, ModBlocks.SPICE_SAND_OXIDIZED.get().defaultBlockState(), 3);
            }
        }
    }

    private boolean isExposedToAir(ServerLevel level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (level.getBlockState(pos.relative(direction)).isAir()) {
                return true;
            }
        }
        return false;
    }
}
