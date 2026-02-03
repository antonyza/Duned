package com.antonyza.duned.util;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.item.custom.StillsuitArmorItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class StillsuitUtils {
    // COUNT ARMOR
    public static boolean isWearingAnyStillsuitArmor(Player player){
        for (ItemStack stack : player.getArmorSlots()){
            if (!stack.isEmpty() && stack.getItem() instanceof StillsuitArmorItem){
                return true;
            }
        }
        return false;
    }

    public static int countEquippedStillSuitArmor(Player player){
        int count = 0;
        for (ItemStack stack : player.getArmorSlots()){
            if (!stack.isEmpty() && stack.getItem() instanceof StillsuitArmorItem){
                count++;
            }
        }
        return count;
    }
    public static boolean isWearingAllStillsuitArmor(Player player){
        return countEquippedStillSuitArmor(player) == 4;
    }



    // GET VALUES FROM CONFIG AS THEY ARE
    private static int getConfigValue(EquipmentSlot slot, List<? extends Integer> config){
        if (slot == EquipmentSlot.HEAD){
            return config.get(0);
        }
        if (slot == EquipmentSlot.CHEST){
            return config.get(1);
        }
        if (slot == EquipmentSlot.LEGS){
            return config.get(2);
        }
        if (slot == EquipmentSlot.FEET){
            return config.get(3);
        }
        return 0;
    }
    public static int getDefaultPercentage(EquipmentSlot slot){
        List<? extends Integer> retentionPercentage = DunedConfig.STILLSUIT_RETENTION_PERCENTAGE.get();
        if (retentionPercentage.size() < 4){
            DunedMod.LOGGER.error("Stillsuit retention percentage config is too short! Expected 4 values, got {}. Defaulting retention to 0.", retentionPercentage.size());
            return 0;
        }
        return getConfigValue(slot, retentionPercentage);
    }

    public static int getDefaultTimeReduction(EquipmentSlot slot){
        List<? extends Integer> timeReduction = DunedConfig.STILLSUIT_RETENTION_TIME.get();
        if (timeReduction.size() < 4){
            DunedMod.LOGGER.error("Stillsuit retention time config is too short! Expected 4 values, got {}. Defaulting retention reduction time to 0.", timeReduction.size());
            return 0;
        }
        return getConfigValue(slot, timeReduction);
    }

    public static int getDefaultCapacity(EquipmentSlot slot){
        List<? extends Integer> capacity = DunedConfig.STILLSUIT_WATER_CAPACITY.get();
        if (capacity.size() < 4){
            DunedMod.LOGGER.error("Stillsuit water capacity config is too short! Expected 4 values, got {}. Defaulting water capacity values to 0.", capacity.size());
            return 0;
        }
        return getConfigValue(slot, capacity);
    }


    // GET TOTAL STATS
    public static int getTotalRetentionPercentage(Player player){
        int total = 0;
        for (ItemStack stack : player.getArmorSlots()){
            if (stack.getItem() instanceof StillsuitArmorItem stillsuit){
                total += stillsuit.getRetentionPercentage(stack);
            }
        }
        return GeneralUtils.capInside(0, total, 100);
    }

    public static int getTotalTimeReduction(Player player){
        int total = 0;
        for (ItemStack stack : player.getArmorSlots()){
            if (stack.getItem() instanceof StillsuitArmorItem stillsuit){
                total += stillsuit.getTimeReduction(stack);
            }
        }

        int sweatProcessTime = DunedConfig.SWEAT_PROCESS_TIME.get();
        return GeneralUtils.capInside(0, total, sweatProcessTime);
    }

    public static int getTotalCapacity(Player player){
        int total = 0;
        for (ItemStack stack : player.getArmorSlots()){
            if (stack.getItem() instanceof StillsuitArmorItem stillsuit){
                total += stillsuit.getCapacity(stack);
            }
        }
        return Math.max(0, total);
    }

    public static int getTotalWaterStored(Player player){
        int total = 0;
        for (ItemStack stack : player.getArmorSlots()){
            if (stack.getItem() instanceof StillsuitArmorItem stillsuit){
                total += stillsuit.getWaterStored(stack);
            }
        }
        return total;
    }

    // ADD WATER TO PLAYERS STILLSUIT
    // Adds the amount of water given from bottom to top (boots -> legs -> chest -> helm).
    // Returns the actual positive amount of water added
    // amount should be positive
    public static int addStillsuitWater(Player player, int amount){
        if (amount <= 0) return 0;

        EquipmentSlot[] armorSlots = {
                EquipmentSlot.FEET,
                EquipmentSlot.LEGS,
                EquipmentSlot.CHEST,
                EquipmentSlot.HEAD
        };

        int remaining = amount;
        for (EquipmentSlot slot : armorSlots){
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty() && stack.getItem() instanceof StillsuitArmorItem stillsuit){
                remaining = stillsuit.addWater(stack, remaining);

                if (remaining == 0) break;
            }
        }

        return amount - remaining;
    }

    // REMOVE WATER FROM PLAYERS STILLSUIT
    // Difference here is order: helm -> chest -> legs -> boots
    // amount should be positive
    // Returns absolute (positive) value of water removed.
    public static int removeStillsuitWater(Player player, int amount){
        if (amount <= 0) return 0;
        amount = -amount;

        EquipmentSlot[] armorSlots = {
                EquipmentSlot.HEAD,
                EquipmentSlot.CHEST,
                EquipmentSlot.LEGS,
                EquipmentSlot.FEET
        };

        int remaining = amount;
        for (EquipmentSlot slot : armorSlots){
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty() && stack.getItem() instanceof StillsuitArmorItem stillsuit){
                remaining = stillsuit.addWater(stack, remaining);

                if (remaining == 0) break;
            }
        }

        return Math.abs(amount - remaining);
    }


    // Sets the amount of water all the stillsuit armor pieces worn have.
    // Maintains order (boots -> legs -> chest -> helm)
    // if amount <= 0 just set to 0
    public static void setStillsuitWater(Player player, int amount){
        int maxCapacity = getTotalCapacity(player);
        amount = GeneralUtils.capInside(0, amount, maxCapacity);

        // Clear all first to maintain order
        clearAllWaterStored(player);

        // Add the amount
        addStillsuitWater(player, amount);
    }

    public static void clearAllWaterStored(Player player){
        EquipmentSlot[] armorSlots = {
                EquipmentSlot.FEET,
                EquipmentSlot.LEGS,
                EquipmentSlot.CHEST,
                EquipmentSlot.HEAD
        };

        for (EquipmentSlot slot : armorSlots){
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty() && stack.getItem() instanceof StillsuitArmorItem stillsuit){
                stillsuit.setWaterStored(stack, 0);
            }
        }
    }

    // How much water (mL) per 1 half sweat bar processed based on percentage
    // Currently [0, 500]
    public static int retentionPercentageToWater(int retentionPercentage){
        return retentionPercentage * 10 / 2; // retentionPercentage is [0,100]. * 10 and / 2, since 1 half sweat bar = 500 mL, so [0, 500]
    }

    // Calculates if another sweat filtration process will cause an overfill based on the currently worn stillsuit armor
    public static boolean willOverfill(Player player){
        int totalStillsuitPercentage = StillsuitUtils.getTotalRetentionPercentage(player);

        int processWater = StillsuitUtils.retentionPercentageToWater(totalStillsuitPercentage);
        int currentWater = StillsuitUtils.getTotalWaterStored(player);
        int capacity = StillsuitUtils.getTotalCapacity(player);

        return currentWater + processWater > capacity;
    }

    public static boolean isWaterTankFull(Player player){
        return getTotalWaterStored(player) >= getTotalCapacity(player);
    }
}
