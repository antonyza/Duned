package com.antonyza.duned.util;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.datagen.ModTags;
import com.antonyza.duned.item.custom.StillsuitArmorItem;
import com.antonyza.duned.item.custom.StillsuitUpgradeItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;

public class StillsuitUtils {
    // COUNT ARMOR
    public static boolean isWearingAnyStillsuitArmor(Player player){
        for (ItemStack stack : player.getArmorSlots()){
            if (isStillsuit(stack)){
                return true;
            }
        }
        return false;
    }

    public static int countEquippedStillSuitArmor(Player player){
        int count = 0;
        for (ItemStack stack : player.getArmorSlots()){
            if (isStillsuit(stack)){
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

    public static double getNerfFactor(String itemName){
        if (!itemName.contains(":")){ // Turn vanilla armor items to minecraft:material
            itemName = "minecraft:" + itemName;
        }

        double defaultFactor = 0.4; // fallback if default doesnt exist
        for (String entry : DunedConfig.UPGRADED_VANILLA_STILLSUITS_NERF.get()){
            String[] split = entry.split("\\|");
            if (split.length != 2) continue;

            String key = split[0].trim();
            double value;
            try {
                value = Double.parseDouble(split[1].trim());
            }catch (NumberFormatException e){
                continue;
            }

            if (key.equalsIgnoreCase(itemName)){
                return GeneralUtils.capInside(0.0, value, 1.0);
            }
            if (key.equalsIgnoreCase("default")){
                defaultFactor = value;
            }
        }

        return GeneralUtils.capInside(0.0, defaultFactor, 1.0); // not found
    }




    // STILLSUIT ARMOR STUFF
    public static final String STILLSUIT_NBT = "stillsuit_stats";

    public static boolean isStillsuit(ItemStack stack){
        if (stack.isEmpty()) return false;
        return stack.getItem() instanceof StillsuitArmorItem || (stack.hasTag() && stack.getTag() != null && stack.getTag().contains(STILLSUIT_NBT));
    }
    public static boolean canBecomeStillsuit(ItemStack stack){
        return !stack.isEmpty() && stack.is(ModTags.Items.CAN_BECOME_STILLSUIT) && stack.getItem() instanceof Equipable;
    }
    public static boolean canRemoveStillsuit(ItemStack stack){
        return isStillsuit(stack) && !(stack.getItem() instanceof StillsuitArmorItem);
    }

    @Nullable
    public static CompoundTag getStillsuitTag(ItemStack stack){ // FOR GETTERS
        if (!isStillsuit(stack)) return null;

        assert stack.getTag() != null;
        return stack.getTag().getCompound(STILLSUIT_NBT);
    }

    private static CompoundTag getOrCreateStillsuitTag(ItemStack stack){ // FOR SETTERS
        return stack.getOrCreateTagElement(STILLSUIT_NBT);
    }

    public static int getRetentionPercentage(ItemStack stack){
        if (!isStillsuit(stack)) return 0;

        CompoundTag tag = getStillsuitTag(stack);
        if (tag != null && tag.contains("percentage")){
            return tag.getInt("percentage");
        }

        // Default otherwise
        int configValue = getDefaultPercentage(LivingEntity.getEquipmentSlotForItem(stack));
        return GeneralUtils.capInside(0, configValue, 100);
    }
    public static void setRetentionPercentage(ItemStack stack, int percentage){
        if (!isStillsuit(stack)) return;

        CompoundTag tag = getOrCreateStillsuitTag(stack);
        tag.putInt("percentage", GeneralUtils.capInside(0, percentage, 100));
    }


    public static int getTimeReduction(ItemStack stack){
        if (!isStillsuit(stack)) return 0;

        CompoundTag tag = getStillsuitTag(stack);
        if (tag != null && tag.contains("timeReduction")){
            return tag.getInt("timeReduction");
        }

        int configValue = StillsuitUtils.getDefaultTimeReduction(LivingEntity.getEquipmentSlotForItem(stack));
        int sweatProcessTime = DunedConfig.SWEAT_PROCESS_TIME.get();
        return GeneralUtils.capInside(0, configValue, sweatProcessTime);
    }
    public static void setTimeReduction(ItemStack stack, int timeReduction){
        if (!isStillsuit(stack)) return;

        CompoundTag tag = getOrCreateStillsuitTag(stack);
        int sweatProcessTime = DunedConfig.SWEAT_PROCESS_TIME.get();
        tag.putInt("timeReduction", GeneralUtils.capInside(0, timeReduction, sweatProcessTime));
    }


    public static int getCapacity(ItemStack stack){
        if (!isStillsuit(stack)) return 0;

        CompoundTag tag = getStillsuitTag(stack);
        if (tag != null && tag.contains("capacity")){
            return tag.getInt("capacity");
        }

        return StillsuitUtils.getDefaultCapacity(LivingEntity.getEquipmentSlotForItem(stack)); // in mL
    }
    public static void setCapacity(ItemStack stack, int capacity){
        if (!isStillsuit(stack)) return;

        CompoundTag tag = getOrCreateStillsuitTag(stack);
        tag.putInt("capacity", Math.max(0, capacity));
    }


    public static int getWaterStored(ItemStack stack){
        if (!isStillsuit(stack)) return 0;

        CompoundTag tag = getStillsuitTag(stack);
        if (tag != null && tag.contains("waterStored")){
            return tag.getInt("waterStored");
        }

        return 0;
    }
    public static void setWaterStored(ItemStack stack, int amount){
        if (!isStillsuit(stack)) return;

        CompoundTag tag = getOrCreateStillsuitTag(stack);
        int max = getCapacity(stack);

        tag.putInt("waterStored", GeneralUtils.capInside(0, amount, max));
    }
    // Returns excess amount
    // Positive = overflow, negative = underflow
    public static int addWater(ItemStack stack, int amount){
        if (!isStillsuit(stack)) return amount;

        int current = getWaterStored(stack);
        int max = getCapacity(stack);

        int originalAmount = current + amount;
        int cappedAmount = GeneralUtils.capInside(0, originalAmount, max);;

        setWaterStored(stack, cappedAmount);
        return originalAmount - cappedAmount; // return negative as well
    }


    // GET TOTAL STATS
    public static int getTotalRetentionPercentage(Player player){
        int total = 0;
        for (ItemStack stack : player.getArmorSlots()){
            total += getRetentionPercentage(stack);
        }
        return GeneralUtils.capInside(0, total, 100);
    }

    public static int getTotalTimeReduction(Player player){
        int total = 0;
        for (ItemStack stack : player.getArmorSlots()){
            total += getTimeReduction(stack);
        }

        int sweatProcessTime = DunedConfig.SWEAT_PROCESS_TIME.get();
        return GeneralUtils.capInside(0, total, sweatProcessTime);
    }

    public static int getTotalCapacity(Player player){
        int total = 0;
        for (ItemStack stack : player.getArmorSlots()){
            total += getCapacity(stack);
        }
        return Math.max(0, total);
    }

    public static int getTotalWaterStored(Player player){
        int total = 0;
        for (ItemStack stack : player.getArmorSlots()){
            total += getWaterStored(stack);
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
            if (isStillsuit(stack)){
                remaining = addWater(stack, remaining);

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
            if (isStillsuit(stack)){
                remaining = addWater(stack, remaining);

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
            if (isStillsuit(stack)){
                setWaterStored(stack, 0);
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
        int totalStillsuitPercentage = getTotalRetentionPercentage(player);

        int processWater = retentionPercentageToWater(totalStillsuitPercentage);
        int currentWater = getTotalWaterStored(player);
        int capacity = getTotalCapacity(player);

        return currentWater + processWater > capacity;
    }

    public static boolean isWaterTankFull(Player player){
        return getTotalWaterStored(player) >= getTotalCapacity(player);
    }



    // STILLSUIT BUILDER (turning to stillsuit + upgrades)
    public static UpgradeBuilder makeStillsuit(ItemStack stack){
        return new UpgradeBuilder(stack);
    }
    public static void removeStillsuit(ItemStack stack){
        if (!canRemoveStillsuit(stack)) return;

        CompoundTag tag = stack.getTag();
        assert tag != null;
        tag.remove(STILLSUIT_NBT);

        if (tag.isEmpty()){
            stack.setTag(null);
        }
    }


    public static final String STILLSUIT_UPGRADES_NBT = "upgrades";
    @Nullable
    public static CompoundTag getStillsuitUpgradesTag(ItemStack stack){ // FOR GETTERS
        return hasStillsuitUpgradesTag(stack) ? Objects.requireNonNull(getStillsuitTag(stack)).getCompound(STILLSUIT_UPGRADES_NBT) : null;
    }

    @Nullable
    public static CompoundTag getOrCreateStillsuitUpgradesTag(ItemStack stack){
        if (hasStillsuitUpgradesTag(stack)) return getStillsuitUpgradesTag(stack); // get if it exists

        // else create if its a stillsuit
        CompoundTag stillsuitTag = getStillsuitTag(stack);
        if (stillsuitTag == null) return null;

        CompoundTag upgradesTag = new CompoundTag();
        stillsuitTag.put(STILLSUIT_NBT, upgradesTag);
        return upgradesTag;
    }

    public static boolean hasStillsuitUpgradesTag(ItemStack stack){
        CompoundTag stillsuitTag = getStillsuitTag(stack);
        return stillsuitTag != null && stillsuitTag.contains(STILLSUIT_UPGRADES_NBT);
    }


    public static boolean canUpgradeStillsuit(ItemStack stillsuit, ItemStack upgrade){
        if (!isStillsuit(stillsuit) || !StillsuitUpgradeItem.isUpgradeItem(upgrade)){
            return false;
        }

        // Do not downgrade
        CompoundTag upgradesTag = getStillsuitUpgradesTag(stillsuit);
        if (upgradesTag != null) {
            StillsuitUpgradeItem upgradeItem = (StillsuitUpgradeItem) upgrade.getItem();
            if (upgradesTag.contains(upgradeItem.type.nbtKey)) {
                int currentTier = upgradesTag.getInt(upgradeItem.type.nbtKey);
                return upgradeItem.tier.ordinal() > currentTier;
            }
        }
        return true; // doesnt have any upgrades if null or doesnt contain specific nbt key
    }
    public static void setUpgrade(ItemStack stillsuit, ItemStack upgrade){
        CompoundTag upgradesTag = getOrCreateStillsuitUpgradesTag(stillsuit);
        if (upgradesTag == null) return;

        StillsuitUpgradeItem upgradeItem = (StillsuitUpgradeItem) upgrade.getItem();
        upgradesTag.putInt(upgradeItem.type.nbtKey, upgradeItem.tier.ordinal());
    }

    public static class UpgradeBuilder{
        private final ItemStack stack;

        private UpgradeBuilder(ItemStack stack){
            this.stack = stack;
            if (canBecomeStillsuit(stack)) getOrCreateStillsuitTag(stack); // Turn to stillsuit with nbt tag
        }

        public UpgradeBuilder withRetentionPercentage(int percentage){
            setRetentionPercentage(stack, percentage); // Setters wont set anything if item stack wasnt able to turn into a stillsuit
            return this;
        }

        public UpgradeBuilder withTimeReduction(int timeReduction){
            setTimeReduction(stack, timeReduction);
            return this;
        }

        public UpgradeBuilder withCapacity(int capacity){
            setCapacity(stack, capacity);
            return this;
        }

        public UpgradeBuilder withWaterStored(int waterStored){
            setWaterStored(stack, waterStored);
            return this;
        }
    }
}
