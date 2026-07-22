package com.antonyza.duned.features.heat;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class AbstractHeatBlockEntity extends BlockEntity implements IHeatBlock {

    protected double currentTemp = HeatUtils.AMBIENT_TEMP;
    private double maxTemp = 1000.0;
    private double heatupRate = 2.0;
    private double cooldownRate = 1.0;

    public AbstractHeatBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public AbstractHeatBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, double maxTemp) {
        super(type, pos, state);
        this.maxTemp = maxTemp;
    }

    public AbstractHeatBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, double maxTemp, double heatupRate, double coolDownRate) {
        super(type, pos, state);
        this.maxTemp = maxTemp;
        this.heatupRate = heatupRate;
        this.cooldownRate = coolDownRate;
    }

    // --- IHEATBLOCK  ---

    @Override
    public double getTemperature() {
        return this.currentTemp;
    }

    @Override
    public void setTemperature(double temp) {
        this.currentTemp = temp;
    }

    @Override
    public double getMaxTemperature() {
        return this.maxTemp;
    }

    @Override
    public double getHeatupRate() {
        return this.heatupRate;
    }

    @Override
    public double getCooldownRate() {
        return this.cooldownRate;
    }

    // --- NBT ---

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putDouble("currentTemp", this.currentTemp);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        if (tag.contains("currentTemp")) {
            this.currentTemp = tag.getDouble("currentTemp");
        }
    }
}
