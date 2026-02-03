package com.antonyza.duned.item;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.item.custom.SpiceMelange;
import com.antonyza.duned.item.custom.StillsuitArmorItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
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

    public static final RegistryObject<Item> STILLSUIT_HELMET = ITEMS.register("stillsuit_helmet",
            () -> new StillsuitArmorItem(ModArmorMaterials.STILLSUIT, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> STILLSUIT_CHESTPLATE = ITEMS.register("stillsuit_chestplate",
            () -> new StillsuitArmorItem(ModArmorMaterials.STILLSUIT, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistryObject<Item> STILLSUIT_LEGGINGS = ITEMS.register("stillsuit_leggings",
            () -> new StillsuitArmorItem(ModArmorMaterials.STILLSUIT, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final RegistryObject<Item> STILLSUIT_BOOTS = ITEMS.register("stillsuit_boots",
            () -> new StillsuitArmorItem(ModArmorMaterials.STILLSUIT, ArmorItem.Type.BOOTS, new Item.Properties()));

    public static final RegistryObject<Item> SWEAT_BUCKET = ITEMS.register("sweat_bucket",
            () -> new BucketItem(ModFluids.SWEAT_SOURCE, new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}