package com.antonyza.duned.features.general.block.entity;

import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.registry.ModBlockEntities;
import com.antonyza.duned.registry.ModParticles;
import com.antonyza.duned.features.general.GeneralUtils;
import com.antonyza.duned.features.general.block.BoilingPotBlock;
import com.antonyza.duned.features.general.block.CampfirePotBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CampfirePotBlockEntity extends BlockEntity {
    private int waterLevel = 0;
    private int boilTicks = 0;
    private int burnTicks = 6000; // for spicy fire

    public CampfirePotBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPICY_CAMPFIRE_POT_BE.get(), pos, state);
    }

    public static void boilTick(Level level, BlockPos pos, BlockState state, CampfirePotBlockEntity be) {
        // SPICY FIRE BURN TICKS
        if (state.getValue(CampfirePotBlock.SPICY_FIRE)){
            if (be.burnTicks > 0) {
                be.burnTicks--;
                if (be.burnTicks % 20 == 0) {
                    be.markUpdated();
                }
            }else{
                level.blockEvent(pos, state.getBlock(), 1, 0);  // burn out event
                return;
            }
        }else if (be.burnTicks != SpicyCampfireBlockEntity.getMaxBurnTicks()) { // if not spicy refresh
            be.refreshBurnTime();
        }

        // check water
        if (!be.hasWater()) {
            if (be.boilTicks > 0){ // safety check
                be.boilTicks = 0;
                be.markUpdated();
            }
            return;
        }

        // BOIL
        int totalBoilTicks = be.getTotalBoilTicks(state);
        if (be.boilTicks < totalBoilTicks) {
            be.boilTicks++;
            if (be.boilTicks == totalBoilTicks) {
                level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.75F, 1.0F);
            }

            if (be.boilTicks % 20 == 0 || be.boilTicks >= totalBoilTicks) be.markUpdated();
        }else{
            be.boilTicks = totalBoilTicks;
        }
    }

    public static void cooldownTick(Level level, BlockPos pos, BlockState state, CampfirePotBlockEntity be) {
        if (be.boilTicks > 0 && !be.isBoiled(state)) {
            be.boilTicks = Math.max(0, be.boilTicks - 2);
            if (be.boilTicks % 20 == 0) be.markUpdated();
        }
    }

    public static void particleTick(Level level, BlockPos pos, BlockState state, CampfirePotBlockEntity potBE) {
        RandomSource random = level.random;

        if (potBE.isBoiling(state)) {
            if (random.nextFloat() < 0.05F) {
                double x = (double) pos.getX() + (double) 0.5F + (random.nextDouble() * 0.4 - 0.2);
                double y = (double) pos.getY() + (double) 0.875F;
                double z = (double) pos.getZ() + (double) 0.5F + (random.nextDouble() * 0.4 - 0.2);
                double motionY = random.nextBoolean() ? 0.015 : 0.005;
                level.addParticle(ModParticles.STEAM.get(), x, y, z, (double) 0.0F, motionY, (double) 0.0F);
            }

            if (potBE.isBoiled(state)) {
                if (random.nextFloat() < 0.2F) {
                    double x = (double) pos.getX() + (double) 0.5F + (random.nextDouble() * 0.4 - 0.2);
                    double y = (double) pos.getY() + 0.88;
                    double z = (double) pos.getZ() + (double) 0.5F + (random.nextDouble() * 0.4 - 0.2);
                    level.addParticle(ParticleTypes.BUBBLE_POP, x, y, z, (double) 0.0F, (double) 0.0F, (double) 0.0F);
                }
            }
        }
    }


    public void setWaterLevel(int level){
        int newLevel = GeneralUtils.clamp(0, level, BoilingPotBlock.capacity);
        if (this.waterLevel == newLevel) return;
        this.waterLevel = newLevel;

        // set boiled to false if empty
        if (this.waterLevel == 0){
            this.boilTicks = 0;
        }

        // Sync with blockstate
        if (this.level != null && !this.level.isClientSide){
            BlockState state = this.getBlockState();
            if (state.hasProperty(CampfirePotBlock.LEVEL)){
                this.level.setBlock(this.worldPosition, state.setValue(CampfirePotBlock.LEVEL, this.waterLevel), 3);
            }
        }

        this.markUpdated();
    }
    public void addWaterLevel(int amount){
        setWaterLevel(this.waterLevel + amount);
    }
    public int getWaterLevel(){
        return this.waterLevel;
    }

    public boolean hasWater(){
        return waterLevel > 0;
    }
    public boolean isBoiling(BlockState state){
        boolean isLit = state.hasProperty(CampfirePotBlock.LIT) && state.getValue(CampfirePotBlock.LIT);
        return hasWater() && isLit;
    }
    public boolean isBoiled(BlockState state){
        if (!state.hasProperty(CampfirePotBlock.SPICY_FIRE) || !hasWater()) return false;
        return this.boilTicks >= getTotalBoilTicks(state);
    }

    public int getBoilTicks(){
        return this.boilTicks;
    }

    public float getBoilingProgress(BlockState state){
        if (!state.hasProperty(CampfirePotBlock.SPICY_FIRE)) return 0.0f;
        return GeneralUtils.clamp(0.0f, (float)boilTicks/(float)getTotalBoilTicks(state), 1.0f);
    }

    public void setBoiledStatus(BlockState state, boolean boilStatus){
        if (!state.hasProperty(CampfirePotBlock.SPICY_FIRE)) return;
        boilTicks = (boilStatus) ? getTotalBoilTicks(state) : 0;
        this.markUpdated();
    }

    public int getTotalBoilTicks(BlockState state){
        if (!state.hasProperty(CampfirePotBlock.SPICY_FIRE)) return -1;

        double speedup = state.getValue(CampfirePotBlock.SPICY_FIRE) ? DunedConfig.SPICY_POT_SPEEDUP.get() : 1.0;
        int totalBoilTicks = (int) ((double)DunedConfig.POT_BOIL_TIME.get()*20 / speedup);
        if (totalBoilTicks == 0) return 1;
        return totalBoilTicks;
    }

    private void markUpdated() {
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
            this.level.updateNeighbourForOutputSignal(this.getBlockPos(), this.getBlockState().getBlock());
        }
    }

    public void dowse() {
        burnTicks = 0;
        if (this.level != null) {
            this.markUpdated();
        }
    }

    public void refreshBurnTime(){
        this.burnTicks = SpicyCampfireBlockEntity.getMaxBurnTicks();
        this.markUpdated();
    }

    public int getBurnTicks(){
        return burnTicks;
    }
    public void setBurnTicks(int burnTicks){
        this.burnTicks = GeneralUtils.clamp(0, burnTicks, SpicyCampfireBlockEntity.getMaxBurnTicks());
        this.markUpdated();
    }

    @Override
    public void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("waterLevel", this.waterLevel);
        tag.putInt("boilTicks", this.boilTicks);
        tag.putInt("burnTicks", this.burnTicks);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        this.waterLevel = tag.getInt("waterLevel");
        this.boilTicks = tag.getInt("boilTicks");
        this.burnTicks = tag.getInt("burnTicks");
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }
}
