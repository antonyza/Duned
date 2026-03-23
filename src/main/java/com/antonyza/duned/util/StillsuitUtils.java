package com.antonyza.duned.util;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.datagen.ModTags;
import com.antonyza.duned.item.ModItems;
import com.antonyza.duned.item.custom.StillsuitArmorItem;
import com.antonyza.duned.item.custom.StillsuitAttachmentItem;
import com.antonyza.duned.item.custom.StillsuitUpgradeItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.stringtemplate.v4.ST;

import javax.annotation.Nullable;
import java.util.ArrayList;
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









    // CONFIG STUFF

    private static int getConfigValue(EquipmentSlot slot, List<? extends Integer> armorConfig){ // FOR DEFAULT STILLSUIT ARMOR CONFIG VALUES
        return switch (slot) {
            case HEAD -> armorConfig.get(0);
            case CHEST -> armorConfig.get(1);
            case LEGS -> armorConfig.get(2);
            case FEET -> armorConfig.get(3);
            default -> 0;
        };
    }
    private static int getConfigValue(StillsuitUpgradeItem.Tier tier, List<? extends Integer> typeConfig){ // FOR UPGRADES (TIERS)
        return switch (tier) {
            case IRON -> typeConfig.get(0);
            case GOLD -> typeConfig.get(1);
            case DIAMOND -> typeConfig.get(2);
            case NETHERITE -> typeConfig.get(3);
            default -> 0;
        };
    }
    private static int getValidatedConfigValue(EquipmentSlot slot, List<? extends Integer> armorConfig, String configName){
        if (armorConfig == null || armorConfig.size() < 4){
            int size = armorConfig == null ? 0 : armorConfig.size();
            DunedMod.LOGGER.error("{} config is too short! Expected 4 values, got {}. Defaulting to 0.", configName, size);
            return 0;
        }
        return getConfigValue(slot, armorConfig);
    }

    public static int getDefaultPercentage(EquipmentSlot slot){
        return getValidatedConfigValue(slot, DunedConfig.STILLSUIT_RETENTION_PERCENTAGE.get(), "Stillsuit retention percentage");
    }

    public static int getDefaultTimeReduction(EquipmentSlot slot){
        return getValidatedConfigValue(slot, DunedConfig.STILLSUIT_RETENTION_TIME.get(), "Stillsuit retention time");
    }

    public static int getDefaultCapacity(EquipmentSlot slot){
        return getValidatedConfigValue(slot, DunedConfig.STILLSUIT_WATER_CAPACITY.get(), "Stillsuit water capacity");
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











    // STILLSUIT ARMOR STATS

    public static final String STILLSUIT_NBT = "stillsuit_stats";

    public static boolean isStillsuit(ItemStack stack){
        if (stack.isEmpty()) return false;
        return stack.getItem() instanceof StillsuitArmorItem || hasStillsuitTag(stack);
    }
    public static boolean canBecomeStillsuit(ItemStack stack){
        return !stack.isEmpty() && stack.getItem() instanceof Equipable && stack.is(ModTags.Items.CAN_BECOME_STILLSUIT);
    }
    public static boolean canRemoveStillsuit(ItemStack stack){
        return isStillsuit(stack) && !(stack.getItem() instanceof StillsuitArmorItem);
    }

    public static boolean hasStillsuitTag(ItemStack stack){
        return stack.hasTag() && stack.getTag() != null && stack.getTag().contains(STILLSUIT_NBT);
    }

    @Nullable
    public static CompoundTag getStillsuitTag(ItemStack stack){ // FOR GETTERS
        if (!isStillsuit(stack) || !hasStillsuitTag(stack)) return null;

        assert stack.getTag() != null;
        return stack.getTag().getCompound(STILLSUIT_NBT);
    }

    private static CompoundTag getOrCreateStillsuitTag(ItemStack stack){ // FOR SETTERS
        return stack.getOrCreateTagElement(STILLSUIT_NBT);
    }

    public static int getRetentionPercentage(ItemStack stack){
        if (!isStillsuit(stack)) return 0;

        int base;
        CompoundTag tag = getStillsuitTag(stack);
        if (tag != null && tag.contains("percentage")){
            base = tag.getInt("percentage");
        }else{ // Default otherwise
            base = getDefaultPercentage(LivingEntity.getEquipmentSlotForItem(stack));
        }

        int upgradeValue = getUpgradeValue(stack, StillsuitUpgradeItem.Type.RETENTION_PERCENTAGE);
        return GeneralUtils.capInside(0, base + upgradeValue, 100);
    }
    public static void setRetentionPercentage(ItemStack stack, int percentage){
        if (!isStillsuit(stack)) return;

        CompoundTag tag = getOrCreateStillsuitTag(stack);
        tag.putInt("percentage", GeneralUtils.capInside(0, percentage, 100));
    }


    public static int getTimeReduction(ItemStack stack){
        if (!isStillsuit(stack)) return 0;

        int base;
        CompoundTag tag = getStillsuitTag(stack);
        if (tag != null && tag.contains("timeReduction")){
            base = tag.getInt("timeReduction");
        }else{
            base = getDefaultTimeReduction(LivingEntity.getEquipmentSlotForItem(stack));
        }

        int upgradeValue = getUpgradeValue(stack, StillsuitUpgradeItem.Type.TIME_REDUCTION);
        int sweatProcessTime = DunedConfig.SWEAT_PROCESS_TIME.get();
        return GeneralUtils.capInside(0, base + upgradeValue, sweatProcessTime);
    }
    public static void setTimeReduction(ItemStack stack, int timeReduction){
        if (!isStillsuit(stack)) return;

        CompoundTag tag = getOrCreateStillsuitTag(stack);
        int sweatProcessTime = DunedConfig.SWEAT_PROCESS_TIME.get();
        tag.putInt("timeReduction", GeneralUtils.capInside(0, timeReduction, sweatProcessTime));
    }


    public static int getCapacity(ItemStack stack){
        if (!isStillsuit(stack)) return 0;

        int base;
        CompoundTag tag = getStillsuitTag(stack);
        if (tag != null && tag.contains("capacity")){
            base = tag.getInt("capacity");
        }else{
            base = getDefaultCapacity(LivingEntity.getEquipmentSlotForItem(stack));
        }

        int upgradeValue = getUpgradeValue(stack, StillsuitUpgradeItem.Type.WATER_CAPACITY);
        return Math.max(0, base + upgradeValue);
    }
    public static void setCapacity(ItemStack stack, int capacity){
        if (!isStillsuit(stack)) return;

        CompoundTag tag = getOrCreateStillsuitTag(stack);
        tag.putInt("capacity", Math.max(0, capacity));
    }


    public static int getBonusQuenchPercentage(ItemStack stack){
        if (!isStillsuit(stack)) return 0;

        int upgradeValue = getUpgradeValue(stack, StillsuitUpgradeItem.Type.BONUS_QUENCH_PERCENTAGE);
        return  GeneralUtils.capInside(0, upgradeValue, 100);
    }


    public static int getWaterStored(ItemStack stack){
        if (!isStillsuit(stack)) return 0;

        int stored = 0;
        CompoundTag tag = getStillsuitTag(stack);
        if (tag != null && tag.contains("waterStored")){
            stored = tag.getInt("waterStored");
        }

        int capacity = getCapacity(stack);
        return Math.min(stored, capacity);
    }
    public static void setWaterStored(ItemStack stack, int amount){
        if (!isStillsuit(stack)) return;

        CompoundTag tag = getOrCreateStillsuitTag(stack);
        int max = getCapacity(stack);

        tag.putInt("waterStored", GeneralUtils.capInside(0, amount, max));
    }
    public static void refreshWaterStored(ItemStack stack){ // essentially checks if water stored is above capacity and clamps it
        setWaterStored(stack, getWaterStored(stack));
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

    public static int getTotalBonusQuenchPercentage(Player player){
        int total = 0;
        for (ItemStack stack : player.getArmorSlots()){
            total += getBonusQuenchPercentage(stack);
        }
        return GeneralUtils.capInside(0, total, 100);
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
    private static final EquipmentSlot[] FILL_ORDER = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
    public static int addStillsuitWater(Player player, int amount){
        if (amount <= 0) return 0;

        int remaining = amount;
        for (EquipmentSlot slot : FILL_ORDER){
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
    private static final EquipmentSlot[] DRAIN_ORDER = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    public static int removeStillsuitWater(Player player, int amount){
        if (amount <= 0) return 0;
        amount = -amount;

        int remaining = amount;
        for (EquipmentSlot slot : DRAIN_ORDER){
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

    public static StatsBuilder makeStillsuit(ItemStack stack){
        return new StatsBuilder(stack);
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

    @Nullable // null if stillsuit tag doesnt exist
    private static CompoundTag getOrCreateStillsuitUpgradesTag(ItemStack stack){
        if (hasStillsuitUpgradesTag(stack)) return getStillsuitUpgradesTag(stack);
        if (!isStillsuit(stack)) return null; // must have tag or be a stillsuit armor item

        CompoundTag stillsuitTag = getOrCreateStillsuitTag(stack); // create incase of a Stillsuit Armor Item (doesnt have nbt)
        CompoundTag upgradesTag = new CompoundTag();
        stillsuitTag.put(STILLSUIT_UPGRADES_NBT, upgradesTag);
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
        if (!StillsuitUpgradeItem.isUpgradeItem(upgrade)) return;

        CompoundTag upgradesTag = getOrCreateStillsuitUpgradesTag(stillsuit);
        if (upgradesTag == null) return;

        StillsuitUpgradeItem upgradeItem = (StillsuitUpgradeItem) upgrade.getItem();
        upgradesTag.putInt(upgradeItem.type.nbtKey, upgradeItem.tier.ordinal());
    }


    public static void removeUpgrade(ItemStack stillsuit, StillsuitUpgradeItem.Type type){
        CompoundTag upgradesTag = getStillsuitUpgradesTag(stillsuit);
        if (upgradesTag != null && upgradesTag.contains(type.nbtKey)){
            upgradesTag.remove(type.nbtKey);
            if (upgradesTag.isEmpty()){
                CompoundTag stillsuitTag = getStillsuitTag(stillsuit);
                if (stillsuitTag != null){
                    stillsuitTag.remove(STILLSUIT_UPGRADES_NBT);
                }
            }

            if (type == StillsuitUpgradeItem.Type.WATER_CAPACITY){
                refreshWaterStored(stillsuit); // clamp water stored if capacity changed
            }
        }
    }


    public static StillsuitUpgradeItem.Tier getUpgradeTier(ItemStack stillsuit, StillsuitUpgradeItem.Type type){
        CompoundTag upgradesTag = getStillsuitUpgradesTag(stillsuit);
        if (upgradesTag != null && upgradesTag.contains(type.nbtKey)) {
            int tierOrdinal = upgradesTag.getInt(type.nbtKey);
            if (tierOrdinal >= 0 && tierOrdinal < StillsuitUpgradeItem.Tier.values().length) {
                return StillsuitUpgradeItem.Tier.values()[tierOrdinal];
            }
        }
        return StillsuitUpgradeItem.Tier.NONE;
    }

    public static int getUpgradeValue(StillsuitUpgradeItem.Type type, StillsuitUpgradeItem.Tier tier){
        if (tier ==  StillsuitUpgradeItem.Tier.NONE) return 0;

        // SINGLE TIER
        if (tier == StillsuitUpgradeItem.Tier.SINGLE){
            return switch (type){
                case BONUS_QUENCH_PERCENTAGE -> DunedConfig.STILLSUIT_BONUS_QUENCH_PERCENTAGE_UPGRADE.get();
                default -> 0;
            };
        }

        // MULTIPLE TIER
        List<? extends Integer> config = switch (type){
            case RETENTION_PERCENTAGE -> DunedConfig.STILLSUIT_RETENTION_PERCENTAGE_UPGRADES.get();
            case TIME_REDUCTION -> DunedConfig.STILLSUIT_RETENTION_TIME_UPGRADES.get();
            case WATER_CAPACITY -> DunedConfig.STILLSUIT_WATER_CAPACITY_UPGRADES.get();
            default -> null;
        };
        if (config == null) return 0;

        if (config.size() < 4){
            DunedMod.LOGGER.error("An upgrade config is too short! Expected 4 values, got {}. Defaulting upgrade value to 0.", config.size());
            return 0;
        }

        return getConfigValue(tier, config);
    }
    public static int getUpgradeValue(ItemStack stillsuit, StillsuitUpgradeItem.Type type){
        return getUpgradeValue(type, getUpgradeTier(stillsuit, type));
    }


    public static ItemStack createUpgradeStack(StillsuitUpgradeItem.Type type, StillsuitUpgradeItem.Tier tier){
        Item item = switch (type) {
            case RETENTION_PERCENTAGE -> switch (tier) {
                case IRON -> ModItems.STILLSUIT_UPGRADE_PERCENTAGE_IRON.get();
                case GOLD -> ModItems.STILLSUIT_UPGRADE_PERCENTAGE_GOLD.get();
                case DIAMOND -> ModItems.STILLSUIT_UPGRADE_PERCENTAGE_DIAMOND.get();
                case NETHERITE -> ModItems.STILLSUIT_UPGRADE_PERCENTAGE_NETHERITE.get();
                default -> null;
            };
            case WATER_CAPACITY -> switch (tier) {
                case IRON -> ModItems.STILLSUIT_UPGRADE_WATER_CAPACITY_IRON.get();
                case GOLD -> ModItems.STILLSUIT_UPGRADE_WATER_CAPACITY_GOLD.get();
                case DIAMOND -> ModItems.STILLSUIT_UPGRADE_WATER_CAPACITY_DIAMOND.get();
                case NETHERITE -> ModItems.STILLSUIT_UPGRADE_WATER_CAPACITY_NETHERITE.get();
                default -> null;
            };
            case TIME_REDUCTION -> switch (tier){
                case IRON -> ModItems.STILLSUIT_UPGRADE_TIME_REDUCTION_IRON.get();
                case GOLD -> ModItems.STILLSUIT_UPGRADE_TIME_REDUCTION_GOLD.get();
                case DIAMOND -> ModItems.STILLSUIT_UPGRADE_TIME_REDUCTION_DIAMOND.get();
                case NETHERITE -> ModItems.STILLSUIT_UPGRADE_TIME_REDUCTION_NETHERITE.get();
                default -> null;
            };
            case BONUS_QUENCH_PERCENTAGE -> switch (tier){
                case SINGLE -> ModItems.STILLSUIT_UPGRADE_BONUS_QUENCH_PERCENTAGE.get();
                default -> null;
            };
            default -> null;
        };
        return item != null ? new ItemStack(item) : ItemStack.EMPTY;
    }








    public static final String STILLSUIT_ATTACHMENTS_NBT = "attachments";
    @Nullable
    public static CompoundTag getStillsuitAttachmentsTag(ItemStack stack){ // FOR GETTERS
        return hasStillsuitAttachmentsTag(stack) ? Objects.requireNonNull(getStillsuitTag(stack)).getCompound(STILLSUIT_ATTACHMENTS_NBT) : null;
    }

    @Nullable // null if stillsuit tag doesnt exist
    private static CompoundTag getOrCreateStillsuitAttachmentsTag(ItemStack stack){
        if (hasStillsuitAttachmentsTag(stack)) return getStillsuitAttachmentsTag(stack);
        if (!isStillsuit(stack)) return null; // must have tag or be a stillsuit armor item

        CompoundTag stillsuitTag = getOrCreateStillsuitTag(stack); // create incase of a Stillsuit Armor Item (doesnt have nbt)
        CompoundTag attachmentsTag = new CompoundTag();
        stillsuitTag.put(STILLSUIT_ATTACHMENTS_NBT, attachmentsTag);
        return attachmentsTag;
    }

    public static boolean hasStillsuitAttachmentsTag(ItemStack stack){
        CompoundTag stillsuitTag = getStillsuitTag(stack);
        return stillsuitTag != null && stillsuitTag.contains(STILLSUIT_ATTACHMENTS_NBT);
    }


    // indirectly checks if its a stillsuit as well
    public static boolean hasAttachment(ItemStack stillsuit, StillsuitAttachmentItem.Attachment attachment){
        CompoundTag attachmentsTag = getStillsuitAttachmentsTag(stillsuit);
        return attachmentsTag != null && attachmentsTag.contains(attachment.nbtKey) && attachmentsTag.getBoolean(attachment.nbtKey);
    }

    public static boolean hasAttachment(Player player, StillsuitAttachmentItem.Attachment attachment){
        ItemStack equippedStack = player.getItemBySlot(attachment.getSlot());
        return hasAttachment(equippedStack, attachment);
    }


    public static boolean canAttachStillsuit(ItemStack stillsuit, ItemStack attachment){
        if (!isStillsuit(stillsuit) || !StillsuitAttachmentItem.isAttachmentItem(attachment)){
            return false;
        }

        StillsuitAttachmentItem attachmentItem = (StillsuitAttachmentItem) attachment.getItem();
        EquipmentSlot stillsuitSlot = LivingEntity.getEquipmentSlotForItem(stillsuit);
        if (attachmentItem.attachment.getSlot() != stillsuitSlot) return false; // incompatible piece

        return !hasAttachment(stillsuit, attachmentItem.attachment);
    }


    public static void putAttachment(ItemStack stillsuit, ItemStack attachment){
        if (!StillsuitAttachmentItem.isAttachmentItem(attachment)) return;

        CompoundTag attachmentsTag = getOrCreateStillsuitAttachmentsTag(stillsuit);
        if (attachmentsTag == null) return;

        StillsuitAttachmentItem attachmentItem = (StillsuitAttachmentItem) attachment.getItem();
        attachmentsTag.putBoolean(attachmentItem.attachment.nbtKey, true);
    }


    public static void removeAttachment(ItemStack stillsuit, StillsuitAttachmentItem.Attachment attachment){
        CompoundTag attachmentsTag = getStillsuitAttachmentsTag(stillsuit);
        if (hasAttachment(stillsuit, attachment)){
            assert attachmentsTag != null;
            attachmentsTag.remove(attachment.nbtKey);
            if (attachmentsTag.isEmpty()){
                CompoundTag stillsuitTag = getStillsuitTag(stillsuit);
                if (stillsuitTag != null){
                    stillsuitTag.remove(STILLSUIT_ATTACHMENTS_NBT);
                }
            }
        }
    }


    public static List<StillsuitAttachmentItem.Attachment> getAppliedAttachments(ItemStack stillsuit){
        List<StillsuitAttachmentItem.Attachment> attachments = new ArrayList<>();

        for (StillsuitAttachmentItem.Attachment attachment : StillsuitAttachmentItem.Attachment.values()) {
            if (hasAttachment(stillsuit, attachment)){
                attachments.add(attachment);
            }
        }
        return attachments;
    }



    public static ItemStack createAttachmentStack(StillsuitAttachmentItem.Attachment attachment){
        Item item = switch (attachment) {
            case STILLTUBE -> ModItems.STILLSUIT_ATTACHMENT_STILLTUBE.get();
            default -> null;
        };

        return item != null ? new ItemStack(item) : ItemStack.EMPTY;
    }


    public static class StatsBuilder {
        private final ItemStack stack;

        private StatsBuilder(ItemStack stack){
            this.stack = stack;
            if (canBecomeStillsuit(stack)) getOrCreateStillsuitTag(stack); // Turn to stillsuit with nbt tag (if its not already and can become one)
        }

        public StatsBuilder withRetentionPercentage(int percentage){
            setRetentionPercentage(stack, percentage); // Setters wont set anything if item stack wasnt able to turn into a stillsuit
            return this;
        }

        public StatsBuilder withTimeReduction(int timeReduction){
            setTimeReduction(stack, timeReduction);
            return this;
        }

        public StatsBuilder withCapacity(int capacity){
            setCapacity(stack, capacity);
            return this;
        }

        public StatsBuilder withWaterStored(int waterStored){
            setWaterStored(stack, waterStored);
            return this;
        }
    }
}
