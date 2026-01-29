package com.antonyza.duned.thirst;

import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.network.ModMessages;
import com.antonyza.duned.network.StillsuitPacketHandler;
import com.antonyza.duned.util.GeneralUtils;
import com.antonyza.duned.util.StillsuitUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

// Handles sweat - water process and stillsuit water to body water (drinking)
public class StillsuitProcess {
    private final ThirstData thirstData; // Linked to parent thirst data
    private int sweatProcessTicks = 0; // IN TICKS
    private int lastSweatProcessTicks = -1;

    public boolean drinking = false; // Triggers drinking process
    private boolean lastDrinking = true; // Force initial update on client
    private int drinkingTicks = 0;
    private int lastDrinkingTicks = -1;

    public boolean isScreenOpen = false;

    public StillsuitProcess(ThirstData thirstData){
        this.thirstData = thirstData;
    }

    public void syncStillsuitProcessData(Player player){
        if (player instanceof ServerPlayer serverPlayer){
            if (dataChanged() && isScreenOpen){ // Sync only when stillsuit diagnostics screen is open to avoid sending lots of packets
                ModMessages.sendToPlayer(new StillsuitPacketHandler(sweatProcessTicks, drinking, drinkingTicks), serverPlayer);
                updateLastData();
            }
        }
    }

    public void tick(Player player){
        // Sweat to water process
        if (shouldProcessSweat(player)){
            sweatProcessTicks++;
            int totalReductionTime = StillsuitUtils.getTotalTimeReduction(player);
            int totalProcessTimeTicks = (DunedConfig.SWEAT_PROCESS_TIME.get() - totalReductionTime) * 20;

            if (sweatProcessTicks >= totalProcessTimeTicks) {
                sweatProcessTicks = 0;
                thirstData.addSweatLevel(-1);

                int totalStillsuitPercentage = StillsuitUtils.getTotalRetentionPercentage(player);
                StillsuitUtils.addStillsuitWater(player, totalStillsuitPercentage * 10 / 2); // totalStillsuitPercentage is [0,100]. / 2 since 1 half sweat bar = 500 mL
                if (isScreenOpen){
                    player.playNotifySound(SoundEvents.BOTTLE_FILL_DRAGONBREATH, SoundSource.PLAYERS, 0.5f, 1.0f);
                }
            }
        }else{
            sweatProcessTicks = 0;
        }

        // Drinking process
        // Disable drinking if water stored or thirst limit reached midway
        if (StillsuitUtils.getTotalWaterStored(player) < 500 || thirstData.getThirstLevel() >= 20) {
            drinking = false;
            drinkingTicks = 0;
        }

        if (drinking) {
            drinkingTicks++;
            if (drinkingTicks >= DunedConfig.STILLSUIT_DRINK_TIME.get() * 20) { // FINISHED
                drinking = false;
                drinkingTicks = 0;

                // Transfer water
                StillsuitUtils.removeStillsuitWater(player, 500);
                thirstData.addThirstLevel(1);

                player.playNotifySound(SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.5f, 1.0f);
            }
        }else{
            drinkingTicks = 0;
        }
    }




    public boolean dataChanged(){
        return sweatProcessTicks != lastSweatProcessTicks || drinkingTicks != lastDrinkingTicks || drinking != lastDrinking;
    }

    public void updateLastData(){
        lastSweatProcessTicks = sweatProcessTicks;
        lastDrinking = drinking;
        lastDrinkingTicks = drinkingTicks;
    }

    public boolean shouldProcessSweat(Player player){
        int sweatLevel = thirstData.getSweatLevel();
        return sweatLevel > 0 && StillsuitUtils.isWearingAnyStillsuitArmor(player);
    }

    public void copyFrom(StillsuitProcess process){
        sweatProcessTicks = process.sweatProcessTicks;
        drinking = process.drinking;
        drinkingTicks = process.drinkingTicks;
    }

    public void saveNBT(CompoundTag tag){
        tag.putInt("sweatProcessTicks", sweatProcessTicks);
        tag.putBoolean("drinking", drinking);
        tag.putInt("drinkingTicks", drinkingTicks);
    }
    public void loadNBT(CompoundTag tag){
        sweatProcessTicks = tag.getInt("sweatProcessTicks");
        drinking = tag.getBoolean("drinking");
        drinkingTicks = tag.getInt("drinkingTicks");
    }



    public int getSweatProcessTicks(){
        return sweatProcessTicks;
    }

    public void setSweatProcessTicks(int sweatProcessTicks){
        int max = DunedConfig.SWEAT_PROCESS_TIME.get() * 20;
        this.sweatProcessTicks = GeneralUtils.capInside(0, sweatProcessTicks, max);
    }

    public int getDrinkingTicks(){
        return drinkingTicks;
    }

    public void setDrinkingTicks(int drinkingTicks){
        int max = DunedConfig.STILLSUIT_DRINK_TIME.get() * 20;
        this.drinkingTicks = GeneralUtils.capInside(0, drinkingTicks, max);
    }
}
