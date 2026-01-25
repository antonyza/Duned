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
        return total;
    }

    public static int getTotalTimeReduction(Player player){
        int total = 0;
        for (ItemStack stack : player.getArmorSlots()){
            if (stack.getItem() instanceof StillsuitArmorItem stillsuit){
                total += stillsuit.getTimeReduction(stack);
            }
        }
        return total;
    }

    public static int getTotalCapacity(Player player){
        int total = 0;
        for (ItemStack stack : player.getArmorSlots()){
            if (stack.getItem() instanceof StillsuitArmorItem stillsuit){
                total += stillsuit.getCapacity(stack);
            }
        }
        return total;
    }

    // ADD/REMOVE WATER TO PLAYERS STILLSUIT
    // Adds/removes the amount of water given from bottom to top (boots -> legs -> chest -> helm).
    // Returns actual amount of water added/removed
    // Works for both negative and positive amounts.
    public static int addStillsuitWater(Player player, int amount){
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
}
