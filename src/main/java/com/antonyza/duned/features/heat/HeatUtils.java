package com.antonyza.duned.features.heat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

public class HeatUtils {

    public static final double MIN_TEMP = 20.0;
    public static final double AMBIENT_TEMP = 20.0;

    // How much this block outputs heat
    public static double getHeatOutputFromBlock(Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof IHeatBlock heatBlock) {
            return heatBlock.getHeatOutput();
        }

        Block block = level.getBlockState(pos).getBlock();
        if (block instanceof IHeatBlock heatBlock) {
            return heatBlock.getHeatOutput();
        }

        return AMBIENT_TEMP;
    }

    // Internal temperature
    public static double getTemperatureAt(Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof IHeatBlock heatBlock) {
            return heatBlock.getTemperature();
        }

        return AMBIENT_TEMP;
    }
}
