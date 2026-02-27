package com.antonyza.duned.util;

import com.antonyza.duned.config.Drinkables;
import com.antonyza.duned.config.DunedConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;


public class ThirstUtils {
    // DOESNT CHECK POTIONS
    public static boolean isDrinkable(Item item) {
        return getItemConfigParts(item) != null;
    }
    // CHECKS POTIONS
    public static boolean isDrinkable(ItemStack item){
        if (item.isEmpty()) return false;
        if (getItemConfigParts(item.getItem()) != null) return true;
        return getPotionConfigParts(item) != null;
    }

    // DOESNT CHECK POTIONS
    public static int getThirstValue(Item item) {
        String[] parts = getItemConfigParts(item);

        if (parts != null && parts.length == 2){
            try{
                return Integer.parseInt(parts[1]);
            } catch(NumberFormatException e){
                System.err.println("Duned Mod Config Error: Invalid thirst number for" + parts[1]);
            }
        }
        return 0;
    }
    // CHECKS POTIONS
    public static int getThirstValue(ItemStack item){
       if (item.isEmpty()) return 0;
       if (item.getItem() == Items.POTION){
           return getPotionThirstValue(item);
       }
       return getThirstValue(item.getItem());
    }

    // POTIONS ONLY
    public static int getPotionThirstValue(ItemStack item){
        String[] parts = getPotionConfigParts(item);
        if (parts != null && parts.length == 2){
            try{
                return Integer.parseInt(parts[1]);
            } catch(NumberFormatException e){
                System.err.println("Duned Mod Config Error: Invalid potion thirst number for" + parts[1]);
            }
        }
        return 0;
    }




    private static String[] getItemConfigParts(Item item) {
        if (Drinkables.DRINKABLE_ITEMS == null || Drinkables.DRINKABLE_ITEMS.get() == null) {
            return null;
        }

        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        if (id == null) return null;

        String idString = id.toString();
        List<? extends String> drinks = Drinkables.DRINKABLE_ITEMS.get();

        for (String entry : drinks) {
            if (entry.trim().startsWith(idString + "|")) {
                return entry.split("\\|");
            }
        }
        return null;
    }
    private static String[] getPotionConfigParts(ItemStack item){
        if (item.getItem() != Items.POTION){
            return null;
        }
        if (Drinkables.POTION_THIRST_VALUES == null || Drinkables.POTION_THIRST_VALUES.get() == null) {
            return null;
        }
        Potion potion = PotionUtils.getPotion(item);
        ResourceLocation potionID = ForgeRegistries.POTIONS.getKey(potion);

        if (potionID == null) {
            return null;
        }

        String idString = potionID.toString();
        List<? extends String> potions = Drinkables.POTION_THIRST_VALUES.get();

        for (String entry : potions) {
            if (entry.trim().startsWith(idString + "|")) {
                return entry.split("\\|");
            }
        }
        return null;
    }
}