package com.antonyza.duned.registry;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.campfirepot.item.PurifiedWaterBottle;
import com.antonyza.duned.features.solar.item.SolarWandItem;
import com.antonyza.duned.features.spice.item.SpiceMelange;
import com.antonyza.duned.features.stillsuit.item.StillsuitArmorItem;
import com.antonyza.duned.features.stillsuit.item.StillsuitAttachmentItem;
import com.antonyza.duned.features.stillsuit.item.StillsuitSmithingTemplateItem;
import com.antonyza.duned.features.stillsuit.item.StillsuitUpgradeItem;
import com.antonyza.duned.features.transmutation.item.SpiceMassItem;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, DunedMod.MOD_ID);

    public static final RegistryObject<Item> SPICE_MELANGE_FRESH = ITEMS.register("spice_melange_fresh",
            () -> new SpiceMelange(new Item.Properties()));
    public static final RegistryObject<Item> SPICE_MELANGE_OXIDIZED = ITEMS.register("spice_melange_oxidized",
            () -> new SpiceMelange(new Item.Properties()));
    public static final RegistryObject<Item> SPICY_STEW_FRESH = ITEMS.register("spicy_stew_fresh",
            () -> new BowlFoodItem(new Item.Properties()
                    .stacksTo(1)
                    .food(new FoodProperties.Builder()
                            .nutrition(0)
                            .saturationMod(0.0f)
                            .build())));

    public static final RegistryObject<Item> PURIFIED_WATER_BOTTLE = ITEMS.register("purified_water_bottle",
            () -> new PurifiedWaterBottle(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> STILLSUIT_HELMET = ITEMS.register("stillsuit_helmet",
            () -> new StillsuitArmorItem(ModArmorMaterials.STILLSUIT, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> STILLSUIT_CHESTPLATE = ITEMS.register("stillsuit_chestplate",
            () -> new StillsuitArmorItem(ModArmorMaterials.STILLSUIT, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistryObject<Item> STILLSUIT_LEGGINGS = ITEMS.register("stillsuit_leggings",
            () -> new StillsuitArmorItem(ModArmorMaterials.STILLSUIT, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final RegistryObject<Item> STILLSUIT_BOOTS = ITEMS.register("stillsuit_boots",
            () -> new StillsuitArmorItem(ModArmorMaterials.STILLSUIT, ArmorItem.Type.BOOTS, new Item.Properties()));

    public static final RegistryObject<Item> STILLSUIT_SMITHING_TEMPLATE = ITEMS.register("stillsuit_smithing_template",
            StillsuitSmithingTemplateItem::new);
    public static final RegistryObject<Item> STILLSUIT_UPGRADE_TEMPLATE = ITEMS.register("stillsuit_upgrade_template",
            () -> new StillsuitUpgradeItem(new Item.Properties().stacksTo(16), StillsuitUpgradeItem.Type.TEMPLATE, StillsuitUpgradeItem.Tier.NONE));

    // STILLSUIT UPGRADES
    public static final RegistryObject<Item> STILLSUIT_UPGRADE_PERCENTAGE_IRON = ITEMS.register("stillsuit_upgrade_percentage_iron",
            () -> new StillsuitUpgradeItem(new Item.Properties().stacksTo(4), StillsuitUpgradeItem.Type.RETENTION_PERCENTAGE, StillsuitUpgradeItem.Tier.IRON));
    public static final RegistryObject<Item> STILLSUIT_UPGRADE_PERCENTAGE_GOLD = ITEMS.register("stillsuit_upgrade_percentage_gold",
            () -> new StillsuitUpgradeItem(new Item.Properties().stacksTo(4), StillsuitUpgradeItem.Type.RETENTION_PERCENTAGE, StillsuitUpgradeItem.Tier.GOLD));
    public static final RegistryObject<Item> STILLSUIT_UPGRADE_PERCENTAGE_DIAMOND = ITEMS.register("stillsuit_upgrade_percentage_diamond",
            () -> new StillsuitUpgradeItem(new Item.Properties().stacksTo(4), StillsuitUpgradeItem.Type.RETENTION_PERCENTAGE, StillsuitUpgradeItem.Tier.DIAMOND));
    public static final RegistryObject<Item> STILLSUIT_UPGRADE_PERCENTAGE_NETHERITE = ITEMS.register("stillsuit_upgrade_percentage_netherite",
            () -> new StillsuitUpgradeItem(new Item.Properties().stacksTo(4), StillsuitUpgradeItem.Type.RETENTION_PERCENTAGE, StillsuitUpgradeItem.Tier.NETHERITE));

    public static final RegistryObject<Item> STILLSUIT_UPGRADE_WATER_CAPACITY_IRON = ITEMS.register("stillsuit_upgrade_water_capacity_iron",
            () -> new StillsuitUpgradeItem(new Item.Properties().stacksTo(4), StillsuitUpgradeItem.Type.WATER_CAPACITY, StillsuitUpgradeItem.Tier.IRON));
    public static final RegistryObject<Item> STILLSUIT_UPGRADE_WATER_CAPACITY_GOLD = ITEMS.register("stillsuit_upgrade_water_capacity_gold",
            () -> new StillsuitUpgradeItem(new Item.Properties().stacksTo(4), StillsuitUpgradeItem.Type.WATER_CAPACITY, StillsuitUpgradeItem.Tier.GOLD));
    public static final RegistryObject<Item> STILLSUIT_UPGRADE_WATER_CAPACITY_DIAMOND = ITEMS.register("stillsuit_upgrade_water_capacity_diamond",
            () -> new StillsuitUpgradeItem(new Item.Properties().stacksTo(4), StillsuitUpgradeItem.Type.WATER_CAPACITY, StillsuitUpgradeItem.Tier.DIAMOND));
    public static final RegistryObject<Item> STILLSUIT_UPGRADE_WATER_CAPACITY_NETHERITE = ITEMS.register("stillsuit_upgrade_water_capacity_netherite",
            () -> new StillsuitUpgradeItem(new Item.Properties().stacksTo(4), StillsuitUpgradeItem.Type.WATER_CAPACITY, StillsuitUpgradeItem.Tier.NETHERITE));

    public static final RegistryObject<Item> STILLSUIT_UPGRADE_TIME_REDUCTION_IRON = ITEMS.register("stillsuit_upgrade_time_reduction_iron",
            () -> new StillsuitUpgradeItem(new Item.Properties().stacksTo(4), StillsuitUpgradeItem.Type.TIME_REDUCTION, StillsuitUpgradeItem.Tier.IRON));
    public static final RegistryObject<Item> STILLSUIT_UPGRADE_TIME_REDUCTION_GOLD = ITEMS.register("stillsuit_upgrade_time_reduction_gold",
            () -> new StillsuitUpgradeItem(new Item.Properties().stacksTo(4), StillsuitUpgradeItem.Type.TIME_REDUCTION, StillsuitUpgradeItem.Tier.GOLD));
    public static final RegistryObject<Item> STILLSUIT_UPGRADE_TIME_REDUCTION_DIAMOND = ITEMS.register("stillsuit_upgrade_time_reduction_diamond",
            () -> new StillsuitUpgradeItem(new Item.Properties().stacksTo(4), StillsuitUpgradeItem.Type.TIME_REDUCTION, StillsuitUpgradeItem.Tier.DIAMOND));
    public static final RegistryObject<Item> STILLSUIT_UPGRADE_TIME_REDUCTION_NETHERITE = ITEMS.register("stillsuit_upgrade_time_reduction_netherite",
            () -> new StillsuitUpgradeItem(new Item.Properties().stacksTo(4), StillsuitUpgradeItem.Type.TIME_REDUCTION, StillsuitUpgradeItem.Tier.NETHERITE));


    public static final RegistryObject<Item> STILLSUIT_UPGRADE_BONUS_QUENCH_PERCENTAGE = ITEMS.register("stillsuit_upgrade_bonus_quench_percentage",
            () -> new StillsuitUpgradeItem(new Item.Properties().stacksTo(4), StillsuitUpgradeItem.Type.BONUS_QUENCH_PERCENTAGE, StillsuitUpgradeItem.Tier.SINGLE));




    public static final RegistryObject<Item> STILLSUIT_ATTACHMENT_STILLTUBE = ITEMS.register("stillsuit_attachment_stilltube",
            () -> new StillsuitAttachmentItem(new Item.Properties().stacksTo(1), StillsuitAttachmentItem.Attachment.STILLTUBE));
    public static final RegistryObject<Item> STILLSUIT_ATTACHMENT_STILLHOOD = ITEMS.register("stillsuit_attachment_stillhood",
            () -> new StillsuitAttachmentItem(new Item.Properties().stacksTo(1), StillsuitAttachmentItem.Attachment.STILLHOOD));
    public static final RegistryObject<Item> STILLSUIT_ATTACHMENT_HEATSINK = ITEMS.register("stillsuit_attachment_heatsink",
            () -> new StillsuitAttachmentItem(new Item.Properties().stacksTo(1), StillsuitAttachmentItem.Attachment.HEATSINK));
    public static final RegistryObject<Item> STILLSUIT_ATTACHMENT_WATER_FILTER = ITEMS.register("stillsuit_attachment_water_filter",
            () -> new StillsuitAttachmentItem(new Item.Properties().stacksTo(1), StillsuitAttachmentItem.Attachment.WATER_FILTER));
    public static final RegistryObject<Item> STILLSUIT_ATTACHMENT_STILLAID = ITEMS.register("stillsuit_attachment_stillaid",
            () -> new StillsuitAttachmentItem(new Item.Properties().stacksTo(1), StillsuitAttachmentItem.Attachment.STILLAID));
    public static final RegistryObject<Item> STILLSUIT_ATTACHMENT_STILLPADS = ITEMS.register("stillsuit_attachment_stillpads",
            () -> new StillsuitAttachmentItem(new Item.Properties().stacksTo(1), StillsuitAttachmentItem.Attachment.STILLPADS));
    public static final RegistryObject<Item> STILLSUIT_ATTACHMENT_CRAMPONS = ITEMS.register("stillsuit_attachment_crampons",
            () -> new StillsuitAttachmentItem(new Item.Properties().stacksTo(1), StillsuitAttachmentItem.Attachment.CRAMPONS));
    public static final RegistryObject<Item> STILLSUIT_ATTACHMENT_KINETIC_SOLES = ITEMS.register("stillsuit_attachment_kinetic_soles",
            () -> new StillsuitAttachmentItem(new Item.Properties().stacksTo(1), StillsuitAttachmentItem.Attachment.KINETIC_SOLES));


    public static final RegistryObject<Item> SPICE_MASS = ITEMS.register("spice_mass",
            () -> new SpiceMassItem(new Item.Properties().stacksTo(64)));


    public static final RegistryObject<Item> SOLAR_WAND = ITEMS.register("solar_wand",
            () -> new SolarWandItem(new Item.Properties().stacksTo(1)));


    public static final RegistryObject<Item> SWEAT_BUCKET = ITEMS.register("sweat_bucket",
            () -> new BucketItem(ModFluids.SWEAT_SOURCE, new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}