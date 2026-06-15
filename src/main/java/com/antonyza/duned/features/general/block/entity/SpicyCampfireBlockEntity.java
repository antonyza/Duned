package com.antonyza.duned.features.general.block.entity;

import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.registry.ModBlockEntities;
import com.antonyza.duned.features.general.GeneralUtils;
import com.antonyza.duned.features.general.block.SpicyCampfireBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class SpicyCampfireBlockEntity extends CampfireBlockEntity {
    private int burnTicks = 6000;

    public SpicyCampfireBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public @NotNull BlockEntityType<?> getType(){
        return ModBlockEntities.SPICY_CAMPFIRE_BE.get();
    }

    public static void cookTick(Level level, BlockPos pos, BlockState state, SpicyCampfireBlockEntity be) {
        CampfireBlockEntity.cookTick(level, pos, state, (CampfireBlockEntity)be);

        if (be.burnTicks > 0) {
            be.burnTicks--;
            if (be.burnTicks % 20 == 0) {
                be.markUpdated();
            }
        }else{
            level.blockEvent(pos, state.getBlock(), 1, 0);
            level.setBlock(pos, state.setValue(SpicyCampfireBlock.LIT, false), 3);
            level.playSound(null, pos, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    public static void particleTick(Level level, @NotNull BlockPos pos, BlockState state, SpicyCampfireBlockEntity entity) {
        RandomSource randomsource = level.random;
        if (randomsource.nextFloat() < 0.11F) {
            for(int i = 0; i < randomsource.nextInt(2) + 2; ++i) {
                SpicyCampfireBlock.makeParticles(level, pos, state.getValue(SpicyCampfireBlock.SIGNAL_FIRE), false);
            }
        }

        int l = state.getValue(SpicyCampfireBlock.FACING).get2DDataValue();

        for(int j = 0; j < entity.getItems().size(); ++j) {
            if (!entity.getItems().get(j).isEmpty() && randomsource.nextFloat() < 0.2F) {
                Direction direction = Direction.from2DDataValue(Math.floorMod(j + l, 4));
                float f = 0.3125F;
                double d0 = (double)pos.getX() + 0.5D - (double)((float)direction.getStepX() * 0.3125F) + (double)((float)direction.getClockWise().getStepX() * 0.3125F);
                double d1 = (double)pos.getY() + 0.5D;
                double d2 = (double)pos.getZ() + 0.5D - (double)((float)direction.getStepZ() * 0.3125F) + (double)((float)direction.getClockWise().getStepZ() * 0.3125F);

                for(int k = 0; k < 4; ++k) {
                    level.addParticle(ParticleTypes.SMOKE, d0, d1, d2, 0.0D, 5.0E-4D, 0.0D);
                }
            }
        }
    }

    private void markUpdated() {
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
            this.level.updateNeighbourForOutputSignal(this.getBlockPos(), this.getBlockState().getBlock());
        }
    }

    public void refreshBurnTime(){
        this.burnTicks = getMaxBurnTicks();
        this.markUpdated();
    }

    public int getBurnTicks(){
        return burnTicks;
    }
    public static int getMaxBurnTicks(){
        return DunedConfig.SPICY_CAMPFIRE_BURN_TIME.get() * 20;
    }
    public void setBurnTicks(int burnTicks){
        this.burnTicks = GeneralUtils.clamp(0, burnTicks, getMaxBurnTicks());
        this.markUpdated();
    }

    @Override
    public void dowse() {
        setBurnTicks(0);
        super.dowse();
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        if (tag.contains("burnTicks")) {
            this.burnTicks = tag.getInt("burnTicks");
        }
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("burnTicks", this.burnTicks);
    }

    @Override
    public @NotNull ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }
}
