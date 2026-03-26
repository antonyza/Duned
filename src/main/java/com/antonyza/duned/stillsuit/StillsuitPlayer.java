package com.antonyza.duned.stillsuit;

import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.item.custom.StillsuitAttachmentItem;
import com.antonyza.duned.util.GeneralUtils;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class StillsuitPlayer {
    private final Player player;

    private StillsuitPlayer(Player player){
        this.player = player;
    }

    // PUBLIC CONSTRUCTOR
    public static @NotNull StillsuitPlayer of(@NotNull Player player){
        return new StillsuitPlayer(player);
    }




    // COUNT ARMOR
    public boolean isWearingAnyStillsuitArmor(){
        for (ItemStack stack : player.getArmorSlots()){
            if (StillsuitItem.isStillsuit(stack)){
                return true;
            }
        }
        return false;
    }

    public int countEquippedStillSuitArmor(){
        int count = 0;
        for (ItemStack stack : player.getArmorSlots()){
            if (StillsuitItem.isStillsuit(stack)){
                count++;
            }
        }
        return count;
    }
    public boolean isWearingAllStillsuitArmor(){
        return countEquippedStillSuitArmor() == 4;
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

        for (ItemStack stack : player.getArmorSlots()){
            StillsuitItem stillsuit = StillsuitItem.of(stack);

            // all below return 0 if not a stillsuit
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

    public int getTotalRetentionPercentage(){
        int total = 0;
        for (ItemStack stack : player.getArmorSlots()){
            total += StillsuitItem.of(stack).getRetentionPercentage();
        }
        return GeneralUtils.clamp(0, total, 100);
    }

    public int getTotalTimeReduction(){
        int total = 0;
        for (ItemStack stack : player.getArmorSlots()){
            total += StillsuitItem.of(stack).getTimeReduction();
        }

        int sweatProcessTime = DunedConfig.SWEAT_PROCESS_TIME.get();
        return GeneralUtils.clamp(0, total, sweatProcessTime);
    }

    public int getTotalCapacity(){
        int total = 0;
        for (ItemStack stack : player.getArmorSlots()){
            total += StillsuitItem.of(stack).getCapacity();
        }
        return Math.max(0, total);
    }

    public int getTotalBonusQuenchPercentage(){
        int total = 0;
        for (ItemStack stack : player.getArmorSlots()){
            total += StillsuitItem.of(stack).getBonusQuenchPercentage();
        }
        return GeneralUtils.clamp(0, total, 100);
    }

    public int getTotalWaterStored(){
        int total = 0;
        for (ItemStack stack : player.getArmorSlots()){
            total += StillsuitItem.of(stack).getWaterStored();
        }
        return GeneralUtils.clamp(0, total, getTotalCapacity());
    }

    // ADD WATER TO PLAYERS STILLSUIT
    // Adds the amount of water given from bottom to top (boots -> legs -> chest -> helm).
    // Returns the actual positive amount of water added
    // amount should be positive
    private static final EquipmentSlot[] FILL_ORDER = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
    public int addStillsuitWater(int amount){
        if (amount <= 0) return 0;

        int remaining = amount;
        for (EquipmentSlot slot : FILL_ORDER){
            remaining = StillsuitItem.of(player.getItemBySlot(slot)).addWater(remaining);
            if (remaining == 0) break;
        }

        return amount - remaining;
    }

    // REMOVE WATER FROM PLAYERS STILLSUIT
    // Difference here is order: helm -> chest -> legs -> boots
    // amount should be positive
    // Returns absolute (positive) value of water removed.
    private static final EquipmentSlot[] DRAIN_ORDER = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    public int removeStillsuitWater(int amount){
        if (amount <= 0) return 0;
        amount = -amount;

        int remaining = amount;
        for (EquipmentSlot slot : DRAIN_ORDER){
            remaining = StillsuitItem.of(player.getItemBySlot(slot)).addWater(remaining);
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
        for (ItemStack stack : player.getArmorSlots()){
            StillsuitItem.of(stack).setWaterStored(0);
        }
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
