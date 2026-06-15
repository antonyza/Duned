package com.antonyza.duned.features.stillsuit;

import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.features.stillsuit.item.StillsuitAttachmentItem;
import com.antonyza.duned.registry.ModMessages;
import com.antonyza.duned.features.stillsuit.network.StillsuitPacketHandler;
import com.antonyza.duned.features.thirst.ThirstData;
import com.antonyza.duned.features.general.GeneralUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

// Handles sweat - water process and stillsuit water to body water (drinking)
public class StillsuitProcess {
    private final ThirstData thirstData; // Linked to parent thirst data

    public enum Status{
        ACTIVE, // processing sweat
        PAUSED, // paused (will change to inactive if cant process sweat)
        INACTIVE; // cant process sweat

        public static Status byID(int id){
            if (id < 0 || id >= values().length) return INACTIVE;
            return values()[id];
        }
    }

    private Status sweatProcessStatus = Status.INACTIVE;
    private Status lastSweatProcessStatus = Status.INACTIVE;
    private int sweatProcessTicks = 0; // IN TICKS
    private int lastSweatProcessTicks = -1;
    private int processedToWater = 0; // Amount of sweat processed to water during the sweat filtration process
    private int sprintingTicks = 0; // for kinetic soles attachment

    private boolean drinking = false; // Triggers drinking process
    private boolean lastDrinking = false;
    private int drinkingTicks = 0;
    private int lastDrinkingTicks = -1;
    private int removedWater = 0; // Amount of water drank (removed from stillsuit) during the drinking process

    private boolean isScreenOpen = false;

    public StillsuitProcess(ThirstData thirstData){
        this.thirstData = thirstData;
    }

    public void syncStillsuitProcessData(Player player){
        if (player instanceof ServerPlayer serverPlayer){
            if (dataChanged() && isScreenOpen){ // Sync only when stillsuit diagnostics screen is open to avoid sending lots of packets
                ModMessages.sendToPlayer(new StillsuitPacketHandler(sweatProcessStatus.ordinal(), sweatProcessTicks, drinking, drinkingTicks), serverPlayer);
                updateLastData();
            }
        }
    }

    public void tick(Player player){
        StillsuitPlayer sPlayer = StillsuitPlayer.of(player);

        handleSweatProcessing(sPlayer);
        handleDrinking(sPlayer);
        handleAttachments(sPlayer);
    }




    public void handleSweatProcessing(StillsuitPlayer sPlayer){

        // Update process status
        // May be set inactive if not possible to process sweat anymore
        // Restarts the process if it can process
        sweatProcessStatus = getValidatedSweatProcessStatus(sPlayer.player, sweatProcessStatus);
        if (sweatProcessStatus == Status.ACTIVE) {
            sweatProcessTicks++;
            int totalProcessTimeTicks = getTotalSweatProcessTicks(sPlayer);
            float progress = (float)sweatProcessTicks / (float)totalProcessTimeTicks * 100; // 0-100%

            int totalWaterExpected = StillsuitUtils.retentionPercentageToWater(sPlayer.getTotalRetentionPercentage());
            if (progress >= 90.0f && progress <= 100.0f){ // slowly add the expected water from 90% -> 100%
                float localProgress = (progress - 90.0f) / 10.0f;
                int waterExpectedSoFar = (int) (localProgress * totalWaterExpected);
                int toAdd = waterExpectedSoFar - processedToWater; // add the amount to the "expected" value
                if (toAdd > 0){
                    sPlayer.addStillsuitWater(toAdd);
                    processedToWater += toAdd;
                }
            }

            // End
            if (sweatProcessTicks >= totalProcessTimeTicks){
                thirstData.addSweatLevel(-1);

                int remainder = totalWaterExpected - processedToWater; // ensure at the end that the correct amount of water is given to player
                if (remainder > 0){
                    sPlayer.addStillsuitWater(remainder);
                }

                processedToWater = 0;
                sweatProcessTicks = 0;
                sweatProcessStatus = getValidatedSweatProcessStatus(sPlayer.player, sweatProcessStatus); // Update instantly to not cause desync issues in stillsuit screen stats (mid-ticks)

                if (isScreenOpen){
                    sPlayer.player.playNotifySound(SoundEvents.BOTTLE_FILL_DRAGONBREATH, SoundSource.PLAYERS, 0.5f, 1.0f);
                }
            }
        }else if (sweatProcessStatus != Status.PAUSED){ // Reset ticks only when not paused
            sweatProcessTicks = 0;
            if (processedToWater > 0){ // If aborted midway
                if (sPlayer.isWearingAllStillsuitArmor()){ // remove from stillsuit
                    sPlayer.removeStillsuitWater(processedToWater);
                }else if (thirstData.getSweatLevel() > 0){ // remove 1 (half) sweat bar worst case (not wearing stillsuit)
                    thirstData.addSweatLevel(-1);
                }
            }
            processedToWater = 0;
        }
    }




    public void handleDrinking(StillsuitPlayer sPlayer){

        // Drinking process (disable if data changed midway)
        if (!canDrink(sPlayer.player)) {
            drinking = false;
        }

        if (drinking) {
            drinkingTicks++;
            int totalDrinkingTimeTicks = DunedConfig.STILLSUIT_DRINK_TIME.get() * 20;
            float progress = (float)drinkingTicks / (float)totalDrinkingTimeTicks;

            // Slowly remove from stillsuit (0-100% progress)
            int expectedToBeRemoved = 500;
            int expectedToBeRemovedSoFar = (int) (progress * (float)expectedToBeRemoved);
            int toRemove = expectedToBeRemovedSoFar - removedWater;
            if (toRemove > 0){
                sPlayer.removeStillsuitWater(toRemove);
                removedWater += toRemove;
            }

            // End
            if (drinkingTicks >= totalDrinkingTimeTicks) {
                thirstData.addThirstLevel(1);

                int remainder = expectedToBeRemoved - removedWater;
                if (remainder != 0){ // make sure exactly 500mB is removed at the end
                    sPlayer.removeStillsuitWater(remainder);
                }

                drinkingTicks = 0;
                removedWater = 0;
                drinking = false;

                sPlayer.player.playNotifySound(SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.5f, 1.0f);
            }
        }else{
            drinkingTicks = 0;
            if (removedWater > 0){
                sPlayer.addStillsuitWater(removedWater); // Restore water to player if drinking cancelled midway
            }
            removedWater = 0;
        }
    }



    public void handleAttachments(StillsuitPlayer sPlayer){

        // STILLTUBE (AUTO-DRINK)
        if (sPlayer.hasAttachment(StillsuitAttachmentItem.Attachment.STILLTUBE)){
            if (sPlayer.player.tickCount % (DunedConfig.STILLSUIT_DRINK_TIME.get() * 20 + 20) == 0) setDrinking(sPlayer.player, true); // roughly 1 second delay per drink
        }

        // HEATSINK (EXTINGUISH)
        if (sPlayer.hasAttachment(StillsuitAttachmentItem.Attachment.HEATSINK)){
            int waterRequired = DunedConfig.STILLSUIT_HEAT_SINK_WATER.get();
            if (sPlayer.player.isOnFire() && !sPlayer.player.hasEffect(MobEffects.FIRE_RESISTANCE) && sPlayer.getTotalWaterStored() >= waterRequired){
                sPlayer.player.clearFire();
                sPlayer.player.extinguishFire();
                sPlayer.player.playNotifySound(SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1.0F, 1.3F);
                sPlayer.player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 200, 0));
                sPlayer.removeStillsuitWater(waterRequired);
            }
        }

        // KINETIC SOLES (speed up sweat process when sprinting)+
        if (sPlayer.hasAttachment(StillsuitAttachmentItem.Attachment.KINETIC_SOLES) && sweatProcessStatus == Status.ACTIVE){
            if (sPlayer.player.isSprinting()) sprintingTicks++;
            if (sprintingTicks >= 5){
                sprintingTicks = 0;
                sweatProcessTicks++;
            }
        }else{
            sprintingTicks = 0;
        }
    }



    public boolean dataChanged(){
        return sweatProcessStatus != lastSweatProcessStatus || sweatProcessTicks != lastSweatProcessTicks || drinking != lastDrinking || drinkingTicks != lastDrinkingTicks;
    }

    public void updateLastData(){
        lastSweatProcessStatus = sweatProcessStatus;
        lastSweatProcessTicks = sweatProcessTicks;
        lastDrinking = drinking;
        lastDrinkingTicks = drinkingTicks;
    }

    public boolean canProcessSweat(Player player){
        int sweatLevel = thirstData.getSweatLevel();
        StillsuitPlayer sPlayer = StillsuitPlayer.of(player);
        return sweatLevel > 0 && sPlayer.isWearingAnyStillsuitArmor() && sPlayer.getTotalWaterStored() < sPlayer.getTotalCapacity() + processedToWater;
    }

    public boolean canDrink(Player player){
        StillsuitPlayer sPlayer = StillsuitPlayer.of(player);
        return sPlayer.getTotalWaterStored() >= 500 - removedWater && thirstData.getThirstLevel() < 20;
    }

    public void copyFrom(StillsuitProcess process){
        sweatProcessStatus = process.sweatProcessStatus;
        sweatProcessTicks = process.sweatProcessTicks;
        processedToWater = process.processedToWater;
        drinking = process.drinking;
        drinkingTicks = process.drinkingTicks;
        removedWater = process.removedWater;
    }

    public void saveNBT(CompoundTag stillsuitTag){
        stillsuitTag.putInt("sweatProcessStatus", sweatProcessStatus.ordinal());
        stillsuitTag.putInt("sweatProcessTicks", sweatProcessTicks);
        stillsuitTag.putInt("processedToWater", processedToWater);
        stillsuitTag.putBoolean("drinking", drinking);
        stillsuitTag.putInt("drinkingTicks", drinkingTicks);
        stillsuitTag.putInt("removedWater", removedWater);
    }
    public void loadNBT(CompoundTag stillsuitTag){
        sweatProcessStatus = Status.byID(stillsuitTag.getInt("sweatProcessStatus"));
        sweatProcessTicks = stillsuitTag.getInt("sweatProcessTicks");
        processedToWater = stillsuitTag.getInt("processedToWater");
        drinking = stillsuitTag.getBoolean("drinking");
        drinkingTicks = stillsuitTag.getInt("drinkingTicks");
        removedWater = stillsuitTag.getInt("removedWater");
    }


    public void updateFromClientPacket(int sweatProcessStatusOrdinal, int sweatProcessTicks, boolean drinking, int drinkingTicks){
        this.sweatProcessStatus = Status.byID(sweatProcessStatusOrdinal);
        this.sweatProcessTicks = sweatProcessTicks;
        this.drinking = drinking;
        this.drinkingTicks = drinkingTicks;
    }


    public Status getSweatProcessStatus(){
        return sweatProcessStatus;
    }

    private Status getValidatedSweatProcessStatus(Player player, Status intendedStatus){
        if (!canProcessSweat(player)){
            return Status.INACTIVE; // Return inactive always if player cannot process sweat
        }
        if (intendedStatus != Status.PAUSED){
            return Status.ACTIVE; // Restart process if not active (can process sweat here)
        }
        return intendedStatus; // Keep paused otherwise
    }

    public void setSweatProcessStatus(Player player, Status newStatus){
        this.sweatProcessStatus = getValidatedSweatProcessStatus(player, newStatus);
    }

    public void pauseSweatProcess(Player player, boolean setPaused){
        if (setPaused)
            this.sweatProcessStatus = getValidatedSweatProcessStatus(player, Status.PAUSED); // try to set paused
        else
            this.sweatProcessStatus =  getValidatedSweatProcessStatus(player, Status.ACTIVE); // try to set active
    }

    public int getSweatProcessTicks(){
        return sweatProcessTicks;
    }

    public void setSweatProcessTicks(int sweatProcessTicks){
        int max = DunedConfig.SWEAT_PROCESS_TIME.get() * 20;
        this.sweatProcessTicks = GeneralUtils.clamp(0, sweatProcessTicks, max);
    }

    public int getTotalSweatProcessTicks(StillsuitPlayer sPlayer){
        int totalReductionTime = sPlayer.getTotalTimeReduction();
        int totalProcessTimeTicks = (DunedConfig.SWEAT_PROCESS_TIME.get() - totalReductionTime) * 20;
        if (totalProcessTimeTicks == 0) totalProcessTimeTicks = 1;

        return totalProcessTimeTicks;
    }

    public boolean isDrinking(){
        return drinking;
    }

    public void setDrinking(Player player, boolean drinking){
        if (!canDrink(player)){ // Disable if player cant drink
            this.drinking = false;
        }else{
            this.drinking = drinking;
        }
    }

    public int getDrinkingTicks(){
        return drinkingTicks;
    }

    public void setDrinkingTicks(int drinkingTicks){
        int max = DunedConfig.STILLSUIT_DRINK_TIME.get() * 20;
        this.drinkingTicks = GeneralUtils.clamp(0, drinkingTicks, max);
    }

    public boolean isScreenOpen(){
        return isScreenOpen;
    }

    public void setScreenOpen(Player player, boolean screenOpen){
        isScreenOpen = screenOpen;
        if (isScreenOpen) syncStillsuitProcessData(player); // If opening force a sync immediately so the bar jumps to the correct spot
    }

    public void resetAll(){
        sweatProcessStatus = Status.INACTIVE;
        sweatProcessTicks = 0;
        processedToWater = 0;
        sprintingTicks = 0;
        drinking = false;
        drinkingTicks = 0;
        isScreenOpen = false;
    }
}
