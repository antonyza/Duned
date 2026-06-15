package com.antonyza.duned.features.stillsuit;

import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.features.stillsuit.item.StillsuitAttachmentItem;
import com.antonyza.duned.features.general.GeneralUtils;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class StillsuitPlayer {
    public final Player player;

    private StillsuitPlayer(Player player){
        this.player = player;
    }

    // PUBLIC CONSTRUCTOR
    public static @NotNull StillsuitPlayer of(@NotNull Player player){
        return new StillsuitPlayer(player);
    }




    // COUNT ARMOR

    private static final EquipmentSlot[] TOP_DOWN_ORDER = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final EquipmentSlot[] BOTTOM_UP_ORDER = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
    // iterating gives boots - > helmet
    public @NotNull List<StillsuitItem> getEquippedStillsuitArmor(){
        List<StillsuitItem> stillsuits = new ArrayList<>(4);

        for (EquipmentSlot slot : TOP_DOWN_ORDER) {
            ItemStack stack = player.getItemBySlot(slot);
            if (StillsuitItem.isStillsuit(stack)){
                stillsuits.add(StillsuitItem.of(stack));
            }
        }

        return stillsuits;
    }

    // iterating gives helmet -> boots
    public @NotNull List<StillsuitItem> getEquippedStillsuitArmorReverse(){
        List<StillsuitItem> stillsuits = new ArrayList<>(4);

        for (EquipmentSlot slot : BOTTOM_UP_ORDER) {
            ItemStack stack = player.getItemBySlot(slot);
            if (StillsuitItem.isStillsuit(stack)){
                stillsuits.add(StillsuitItem.of(stack));
            }
        }

        return stillsuits;
    }

    public boolean isWearingAnyStillsuitArmor(){
        return !getEquippedStillsuitArmor().isEmpty();
    }

    public int countEquippedStillSuitArmor(){
        return getEquippedStillsuitArmor().size();
    }
    public boolean isWearingAllStillsuitArmor(){
        return getEquippedStillsuitArmor().size() == 4;
    }




    // TOTAL STATS

    public record Stats(int retentionPercentage, int timeReduction, int capacity, int waterStored, int bonusQuenchPercentage) {
    }
    public Stats getTotalStats() {
        int retentionPercentage = 0;
        int timeReduction = 0;
        int capacity = 0;
        int waterStored = 0;
        int bonusQuenchPercentage = 0;

        for (StillsuitItem stillsuit : getEquippedStillsuitArmor()){
            retentionPercentage += stillsuit.getRetentionPercentage();
            timeReduction += stillsuit.getTimeReduction();
            capacity += stillsuit.getCapacity();
            waterStored += stillsuit.getWaterStored();
            bonusQuenchPercentage += stillsuit.getBonusQuenchPercentage();
        }

        // clamps
        retentionPercentage = GeneralUtils.clamp(0, retentionPercentage, 100);
        timeReduction = GeneralUtils.clamp(0, timeReduction, DunedConfig.SWEAT_PROCESS_TIME.get());
        capacity = Math.max(0, capacity);
        waterStored = GeneralUtils.clamp(0, waterStored, capacity);
        bonusQuenchPercentage = GeneralUtils.clamp(0, bonusQuenchPercentage, 100);

        return new Stats(retentionPercentage, timeReduction, capacity, waterStored, bonusQuenchPercentage);
    }

    public int getTotalRetentionPercentage() {
        int total = 0;
        for (StillsuitItem stillsuit : getEquippedStillsuitArmor()) {
            total += stillsuit.getRetentionPercentage();
        }
        return GeneralUtils.clamp(0, total, 100);
    }

    public int getTotalTimeReduction(){
        int total = 0;
        for (StillsuitItem stillsuit : getEquippedStillsuitArmor()){
            total += stillsuit.getTimeReduction();
        }
        int sweatProcessTime = DunedConfig.SWEAT_PROCESS_TIME.get();
        return GeneralUtils.clamp(0, total, sweatProcessTime);
    }

    public int getTotalCapacity() {
        int total = 0;
        for (StillsuitItem stillsuit : getEquippedStillsuitArmor()) {
            total += stillsuit.getCapacity();
        }
        return Math.max(0, total);
    }

    public int getTotalBonusQuenchPercentage(){
        int total = 0;
        for (StillsuitItem stillsuit : getEquippedStillsuitArmor()){
            total += stillsuit.getBonusQuenchPercentage();
        }
        return GeneralUtils.clamp(0, total, 100);
    }

    public int getTotalWaterStored(){
        int total = 0;
        for (StillsuitItem stillsuit : getEquippedStillsuitArmor()){
            total += stillsuit.getWaterStored();
        }
        return GeneralUtils.clamp(0, total, getTotalCapacity());
    }

    // ADD WATER TO PLAYERS STILLSUIT
    // Adds the amount of water given from bottom to top (boots -> legs -> chest -> helm).
    // Returns the actual positive amount of water added
    // amount should be positive
    public int addStillsuitWater(int amount){
        if (amount <= 0) return 0;

        int remaining = amount;
        for (StillsuitItem stillsuit : getEquippedStillsuitArmorReverse()){
            remaining = stillsuit.addWater(remaining);
            if (remaining == 0) break;
        }

        return amount - remaining;
    }

    // REMOVE WATER FROM PLAYERS STILLSUIT
    // Difference here is order: helm -> chest -> legs -> boots
    // amount should be positive
    // Returns absolute (positive) value of water removed.
    public int removeStillsuitWater(int amount){
        if (amount <= 0) return 0;
        amount = -amount;

        int remaining = amount;
        for (StillsuitItem stillsuit : getEquippedStillsuitArmor()){
            remaining = stillsuit.addWater(remaining);
            if (remaining == 0) break;
        }

        return Math.abs(amount - remaining);
    }


    // Sets the amount of water all the stillsuit armor pieces worn have.
    // Maintains order (boots -> legs -> chest -> helm)
    // if amount <= 0 just set to 0
    public void setStillsuitWater(int amount){
        int maxCapacity = getTotalCapacity();
        amount = GeneralUtils.clamp(0, amount, maxCapacity);

        // Clear all first to maintain order
        clearAllWaterStored();

        // Add the amount
        addStillsuitWater(amount);
    }

    public void clearAllWaterStored(){
        getEquippedStillsuitArmor().forEach(stillsuit -> stillsuit.setWaterStored(0));
    }

    public boolean isWaterTankFull(){
        return getTotalWaterStored() >= getTotalCapacity();
    }





    // ATTACHMENTS

    public boolean hasAttachment(StillsuitAttachmentItem.Attachment attachment){
        ItemStack equippedStack = player.getItemBySlot(attachment.getSlot());
        return StillsuitItem.of(equippedStack).hasAttachment(attachment);
    }
}
