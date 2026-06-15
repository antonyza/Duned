package com.antonyza.duned.features.stillsuit;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.registry.ModItems;
import com.antonyza.duned.features.stillsuit.item.StillsuitAttachmentItem;
import com.antonyza.duned.features.stillsuit.item.StillsuitUpgradeItem;
import com.antonyza.duned.features.general.GeneralUtils;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class StillsuitUtils {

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
                return GeneralUtils.clamp(0.0, value, 1.0);
            }
            if (key.equalsIgnoreCase("default")){
                defaultFactor = value;
            }
        }

        return GeneralUtils.clamp(0.0, defaultFactor, 1.0); // not found
    }






    // UPGRADES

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




    // ATTACHMENTS
    // cache map of attachments -> item
    private static final Map<StillsuitAttachmentItem.Attachment, Item> ATTACHMENT_ITEM_MAP = new EnumMap<>(StillsuitAttachmentItem.Attachment.class);
    public static ItemStack createAttachmentStack(StillsuitAttachmentItem.Attachment attachment){
        if (ATTACHMENT_ITEM_MAP.isEmpty()){
            for (Item registryItem : ForgeRegistries.ITEMS.getValues()){
                if (registryItem instanceof StillsuitAttachmentItem attachmentItem){
                    ATTACHMENT_ITEM_MAP.put(attachmentItem.attachment, attachmentItem);
                }
            }
        }
        Item item = ATTACHMENT_ITEM_MAP.get(attachment);
        return item != null ? new ItemStack(item) : ItemStack.EMPTY;
    }




    // MISC

    // How much water (mL) per 1 half sweat bar processed based on percentage
    // Currently [0, 500]
    public static int retentionPercentageToWater(int retentionPercentage){
        return retentionPercentage * 10 / 2; // retentionPercentage is [0,100]. * 10 and / 2, since 1 half sweat bar = 500 mL, so [0, 500]
    }


}
