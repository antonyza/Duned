package com.antonyza.duned.features.stillsuit;

import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.registry.ModTags;
import com.antonyza.duned.features.stillsuit.item.StillsuitArmorItem;
import com.antonyza.duned.features.stillsuit.item.StillsuitAttachmentItem;
import com.antonyza.duned.features.stillsuit.item.StillsuitUpgradeItem;
import com.antonyza.duned.features.general.GeneralUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class StillsuitItem {
    public static final StillsuitItem EMPTY = new StillsuitItem(ItemStack.EMPTY);
    public static final String STILLSUIT_NBT = "stillsuit_stats";
    public static final String STILLSUIT_UPGRADES_NBT = "upgrades";
    public static final String STILLSUIT_ATTACHMENTS_NBT = "attachments";
    public static final int MAX_ATTACHMENTS = 2;

    public final ItemStack stack; // only held if its a stillsuit item, else ItemStack.EMPTY

    private StillsuitItem(@NotNull ItemStack stack){
        this.stack = stack;
    }

    // PUBLIC CONSTRUCTOR
    public static @NotNull StillsuitItem of(@NotNull ItemStack stack){
        if (!isStillsuit(stack)) return EMPTY;
        return new StillsuitItem(stack);
    }


    // GENERAL STILLSUIT METHODS (static)

    public static boolean isStillsuit(ItemStack stack){
        return !stack.isEmpty() && (stack.getItem() instanceof StillsuitArmorItem || hasStillsuitTag(stack));
    }
    public boolean isStillsuit(){
        return this != EMPTY;
    }

    public static boolean hasStillsuitTag(ItemStack stack){
        return stack.hasTag() && stack.getTag() != null && stack.getTag().contains(STILLSUIT_NBT);
    }
    public boolean hasStillsuitTag(){
        return hasStillsuitTag(stack);
    }

    public static boolean canBecomeStillsuit(ItemStack stack){
        return !stack.isEmpty() && stack.getItem() instanceof Equipable && stack.is(ModTags.Items.CAN_BECOME_STILLSUIT);
    }

    public boolean canRemoveStillsuit(){
        return isStillsuit() && !(stack.getItem() instanceof StillsuitArmorItem);
    }







    // ALL NBT

    @Nullable
    public CompoundTag getStillsuitTag(){ // FOR GETTERS
        if (!isStillsuit()) return null;
        return stack.getTagElement(STILLSUIT_NBT);
    }

    private CompoundTag getOrCreateStillsuitTag(){ // FOR SETTERS
        return stack.getOrCreateTagElement(STILLSUIT_NBT);
    }




    @Nullable // null if EMPTY (stillsuit)
    public CompoundTag getStillsuitUpgradesTag(){ // FOR GETTERS
        CompoundTag stillsuitTag = getStillsuitTag();
        if (stillsuitTag != null && stillsuitTag.contains(STILLSUIT_UPGRADES_NBT)) {
            return stillsuitTag.getCompound(STILLSUIT_UPGRADES_NBT);
        }
        return null;
    }

    @Nullable // null if EMPTY
    private CompoundTag getOrCreateStillsuitUpgradesTag(){
        if (!isStillsuit()) return null;

        // try to get upgrades tag
        CompoundTag upgradesTag = getStillsuitUpgradesTag();
        if (upgradesTag != null) return upgradesTag;

        // not found so create it
        CompoundTag stillsuitTag = getOrCreateStillsuitTag(); // create incase of a Stillsuit Armor Item (which doesnt have nbt)
        upgradesTag = new CompoundTag();
        stillsuitTag.put(STILLSUIT_UPGRADES_NBT, upgradesTag);
        return upgradesTag;
    }




    @Nullable
    public CompoundTag getStillsuitAttachmentsTag(){
        CompoundTag stillsuitTag = getStillsuitTag();
        if (stillsuitTag != null && stillsuitTag.contains(STILLSUIT_ATTACHMENTS_NBT)) {
            return stillsuitTag.getCompound(STILLSUIT_ATTACHMENTS_NBT);
        }
        return null;
    }

    @Nullable // null if stillsuit tag doesnt exist
    private CompoundTag getOrCreateStillsuitAttachmentsTag(){
        if (!isStillsuit()) return null;

        // try to get attachments tag
        CompoundTag attachmentsTag = getStillsuitAttachmentsTag();
        if (attachmentsTag != null) return attachmentsTag;

        // not found so create it
        CompoundTag stillsuitTag = getOrCreateStillsuitTag(); // create incase of a Stillsuit Armor Item (which doesnt have nbt)
        attachmentsTag = new CompoundTag();
        stillsuitTag.put(STILLSUIT_ATTACHMENTS_NBT, attachmentsTag);
        return attachmentsTag;
    }







    // STILLSUIT BUILDER

    public static @NotNull StillsuitItem tryMake(ItemStack stack){
        return (canBecomeStillsuit(stack)) ? new StillsuitItem(stack) : EMPTY;
    }

    public void removeStillsuit(){
        if (!canRemoveStillsuit()) return;
        stack.removeTagKey(STILLSUIT_NBT);
    }

    public StillsuitItem withRetentionPercentage(int percentage){
        setRetentionPercentage(percentage); // Setters wont set anything if EMPTY
        return this;
    }
    public StillsuitItem withTimeReduction(int timeReduction){
        setTimeReduction(timeReduction);
        return this;
    }

    public StillsuitItem withCapacity(int capacity){
        setCapacity(capacity);
        return this;
    }

    public StillsuitItem withWaterStored(int waterStored){
        setWaterStored(waterStored);
        return this;
    }



    // GETTERS/SETTERS

    public int getRetentionPercentage(){
        if (!isStillsuit()) return 0;

        int base;
        CompoundTag tag = getStillsuitTag();
        if (tag != null && tag.contains("percentage")){
            base = tag.getInt("percentage");
        }else{ // Default otherwise
            base = StillsuitUtils.getDefaultPercentage(LivingEntity.getEquipmentSlotForItem(stack));
        }

        int upgradeValue = getUpgradeValue(StillsuitUpgradeItem.Type.RETENTION_PERCENTAGE);
        return GeneralUtils.clamp(0, base + upgradeValue, 100);
    }
    public void setRetentionPercentage(int percentage){
        if (!isStillsuit()) return;

        CompoundTag tag = getOrCreateStillsuitTag();
        tag.putInt("percentage", GeneralUtils.clamp(0, percentage, 100));
    }


    public int getTimeReduction(){
        if (!isStillsuit()) return 0;

        int base;
        CompoundTag tag = getStillsuitTag();
        if (tag != null && tag.contains("timeReduction")){
            base = tag.getInt("timeReduction");
        }else{
            base = StillsuitUtils.getDefaultTimeReduction(LivingEntity.getEquipmentSlotForItem(stack));
        }

        int upgradeValue = getUpgradeValue(StillsuitUpgradeItem.Type.TIME_REDUCTION);
        int sweatProcessTime = DunedConfig.SWEAT_PROCESS_TIME.get();
        return GeneralUtils.clamp(0, base + upgradeValue, sweatProcessTime);
    }
    public void setTimeReduction(int timeReduction){
        if (!isStillsuit()) return;

        CompoundTag tag = getOrCreateStillsuitTag();
        int sweatProcessTime = DunedConfig.SWEAT_PROCESS_TIME.get();
        tag.putInt("timeReduction", GeneralUtils.clamp(0, timeReduction, sweatProcessTime));
    }


    public  int getCapacity(){
        if (!isStillsuit()) return 0;

        int base;
        CompoundTag tag = getStillsuitTag();
        if (tag != null && tag.contains("capacity")){
            base = tag.getInt("capacity");
        }else{
            base = StillsuitUtils.getDefaultCapacity(LivingEntity.getEquipmentSlotForItem(stack));
        }

        int upgradeValue = getUpgradeValue(StillsuitUpgradeItem.Type.WATER_CAPACITY);
        return Math.max(0, base + upgradeValue);
    }
    public void setCapacity(int capacity){
        if (!isStillsuit()) return;

        CompoundTag tag = getOrCreateStillsuitTag();
        tag.putInt("capacity", Math.max(0, capacity));
    }


    public int getBonusQuenchPercentage(){
        if (!isStillsuit()) return 0;

        int upgradeValue = getUpgradeValue(StillsuitUpgradeItem.Type.BONUS_QUENCH_PERCENTAGE);
        return  GeneralUtils.clamp(0, upgradeValue, 100);
    }


    public int getWaterStored(){
        if (!isStillsuit()) return 0;

        int stored = 0;
        CompoundTag tag = getStillsuitTag();
        if (tag != null && tag.contains("waterStored")){
            stored = tag.getInt("waterStored");
        }

        int capacity = getCapacity();
        return Math.min(stored, capacity);
    }
    public void setWaterStored(int amount){
        if (!isStillsuit()) return;

        CompoundTag tag = getOrCreateStillsuitTag();
        int max = getCapacity();

        tag.putInt("waterStored", GeneralUtils.clamp(0, amount, max));
    }
    public void refreshWaterStored(){ // checks if water stored is above capacity and clamps it
        setWaterStored(getWaterStored());
    }

    // Returns excess amount
    // Positive = overflow, negative = underflow
    public int addWater(int amount){
        if (!isStillsuit()) return amount;

        int current = getWaterStored();
        int max = getCapacity();

        int originalAmount = current + amount;
        int cappedAmount = GeneralUtils.clamp(0, originalAmount, max);;

        setWaterStored(cappedAmount);
        return originalAmount - cappedAmount; // return negative as well
    }









    // STILLSUIT UPGRADES

    public boolean hasUpgradeType(StillsuitUpgradeItem.Type type){
        if (type == StillsuitUpgradeItem.Type.TEMPLATE) return false;

        CompoundTag upgradesTag = getStillsuitUpgradesTag();
        return upgradesTag != null && upgradesTag.contains(type.nbtKey);
    }

    public boolean canUpgradeWith(ItemStack upgradeStack) {
        if (!isStillsuit() || !StillsuitUpgradeItem.isUpgradeItem(upgradeStack)) {
            return false;
        }

        StillsuitUpgradeItem newUpgrade = (StillsuitUpgradeItem) upgradeStack.getItem();
        StillsuitUpgradeItem.Tier currentTier = getUpgradeTier(newUpgrade.type);

        return newUpgrade.isBetterThan(currentTier);
    }

    public void setUpgrade(ItemStack upgrade){
        if (!isStillsuit() || !StillsuitUpgradeItem.isUpgradeItem(upgrade)) return;

        CompoundTag upgradesTag = getOrCreateStillsuitUpgradesTag();
        if (upgradesTag == null) return;

        StillsuitUpgradeItem upgradeItem = (StillsuitUpgradeItem) upgrade.getItem();
        upgradesTag.putInt(upgradeItem.type.nbtKey, upgradeItem.tier.ordinal());
    }


    public void removeUpgrade(StillsuitUpgradeItem.Type type){
        if (!hasUpgradeType(type)) return;

        CompoundTag upgradesTag = getStillsuitUpgradesTag();
        upgradesTag.remove(type.nbtKey);
        if (upgradesTag.isEmpty()){
            CompoundTag stillsuitTag = getStillsuitTag();
            if (stillsuitTag != null){
                stillsuitTag.remove(STILLSUIT_UPGRADES_NBT);
            }
        }

        if (type == StillsuitUpgradeItem.Type.WATER_CAPACITY){
            refreshWaterStored(); // clamp water stored if capacity changed
        }
    }


    public StillsuitUpgradeItem.Tier getUpgradeTier(StillsuitUpgradeItem.Type type){
        if (!hasUpgradeType(type)) return StillsuitUpgradeItem.Tier.NONE;

        int tierOrdinal = getStillsuitUpgradesTag().getInt(type.nbtKey);
        StillsuitUpgradeItem.Tier[] tiers = StillsuitUpgradeItem.Tier.values();
        if (tierOrdinal >= 0 && tierOrdinal < tiers.length) {
            return tiers[tierOrdinal];
        }

        return StillsuitUpgradeItem.Tier.NONE;
    }

    public int getUpgradeValue(StillsuitUpgradeItem.Type type){
        return StillsuitUtils.getUpgradeValue(type, getUpgradeTier(type));
    }


    public int getUpgradesCount(){
        CompoundTag upgradesTag = getStillsuitUpgradesTag();
        return upgradesTag != null ? upgradesTag.getAllKeys().size() : 0;
    }
    public List<StillsuitUpgradeItem> getAppliedUpgrades(){
        return getAppliedUpgradeStacks().stream()
                .map(stack -> (StillsuitUpgradeItem) stack.getItem())
                .toList();
    }
    public List<ItemStack> getAppliedUpgradeStacks(){
        List<ItemStack> stacks = new ArrayList<>();
        if (getUpgradesCount() == 0) return stacks;

        for (StillsuitUpgradeItem.Type type : StillsuitUpgradeItem.Type.values()) {
            if (hasUpgradeType(type)) {
                StillsuitUpgradeItem.Tier tier = getUpgradeTier(type);
                ItemStack upgradeStack = StillsuitUtils.createUpgradeStack(type, tier);

                if (!upgradeStack.isEmpty() && upgradeStack.getItem() instanceof StillsuitUpgradeItem) {
                    stacks.add(upgradeStack);
                }
            }
        }
        return stacks;
    }






    // STILLSUIT ATTACHMENTS

    public boolean hasAttachment(StillsuitAttachmentItem.Attachment attachment){
        if (!isStillsuit()) return false;

        CompoundTag attachmentsTag = getStillsuitAttachmentsTag();
        return attachmentsTag != null && attachmentsTag.contains(attachment.nbtKey) && attachmentsTag.getBoolean(attachment.nbtKey);
    }

    public boolean hasAttachment(ItemStack attachment){
        if (!isStillsuit()) return false;

        if (StillsuitAttachmentItem.isAttachmentItem(attachment)){
            StillsuitAttachmentItem attachmentItem = (StillsuitAttachmentItem) attachment.getItem();
            return hasAttachment(attachmentItem.attachment);
        }
        return false;
    }

    public boolean isAttachmentSlotCompatible (ItemStack attachment){
        if (!isStillsuit() || !StillsuitAttachmentItem.isAttachmentItem(attachment)){
            return false;
        }

        StillsuitAttachmentItem attachmentItem = (StillsuitAttachmentItem) attachment.getItem();
        EquipmentSlot stillsuitSlot = LivingEntity.getEquipmentSlotForItem(stack);
        return attachmentItem.attachment.getSlot() == stillsuitSlot;
    }

    public boolean canAttachWith(ItemStack attachment){
        if (!isStillsuit() || !StillsuitAttachmentItem.isAttachmentItem(attachment)){
            return false;
        }

        StillsuitAttachmentItem attachmentItem = (StillsuitAttachmentItem) attachment.getItem();
        if (!isAttachmentSlotCompatible(attachment)) return false; // incompatible piece
        if (hasAttachment(attachmentItem.attachment)) return false; // already has it
        return getAttachmentsCount() < MAX_ATTACHMENTS; // max reached
    }


    public void putAttachment(ItemStack attachment){
        if (!isStillsuit() || !StillsuitAttachmentItem.isAttachmentItem(attachment)) return;

        CompoundTag attachmentsTag = getOrCreateStillsuitAttachmentsTag();
        if (attachmentsTag == null) return;

        StillsuitAttachmentItem attachmentItem = (StillsuitAttachmentItem) attachment.getItem();
        attachmentsTag.putBoolean(attachmentItem.attachment.nbtKey, true);
    }


    public void removeAttachment(StillsuitAttachmentItem.Attachment attachment){
        if (!isStillsuit()) return;

        CompoundTag attachmentsTag = getStillsuitAttachmentsTag();
        if (hasAttachment(attachment)){
            assert attachmentsTag != null;
            attachmentsTag.remove(attachment.nbtKey);
            if (attachmentsTag.isEmpty()){
                CompoundTag stillsuitTag = getStillsuitTag();
                if (stillsuitTag != null){
                    stillsuitTag.remove(STILLSUIT_ATTACHMENTS_NBT);
                }
            }
        }
    }


    // only equipped attachments
    public int getAttachmentsCount(){
        CompoundTag attachmentsTag = getStillsuitAttachmentsTag();
        return attachmentsTag != null ? attachmentsTag.getAllKeys().size() : 0;
    }
    public List<StillsuitAttachmentItem.Attachment> getAppliedAttachments(){
        List<StillsuitAttachmentItem.Attachment> attachments = new ArrayList<>();
        if (getAttachmentsCount() == 0) return attachments;


        for (StillsuitAttachmentItem.Attachment attachment : StillsuitAttachmentItem.Attachment.values()) {
            if (hasAttachment(attachment)){
                attachments.add(attachment);
            }
        }
        return attachments;
    }

}
