package com.antonyza.duned.features.thirst;

import com.antonyza.duned.config.Drinkables;
import com.antonyza.duned.features.stillsuit.item.StillsuitAttachmentItem;
import com.antonyza.duned.features.stillsuit.StillsuitPlayer;
import com.antonyza.duned.features.general.GeneralUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.List;


public class ThirstUtils {
    // DOESNT CHECK POTIONS
    public static boolean isDrinkable(@NotNull Item item) {
        return getItemConfigParts(item) != null;
    }
    // CHECKS POTIONS
    public static boolean isDrinkable(@NotNull ItemStack item){
        if (item.isEmpty()) return false;
        if (getItemConfigParts(item.getItem()) != null) return true;
        return getPotionConfigParts(item) != null;
    }

    // POTIONS ONLY
    public static int getRawPotionThirstValue(@NotNull ItemStack item){
        String[] parts = getPotionConfigParts(item);
        if (parts != null && parts.length == 2){
            try{
                return GeneralUtils.clamp(-20, Integer.parseInt(parts[1]), 20);
            } catch(NumberFormatException e){
                System.err.println("Duned Mod Config Error: Invalid potion thirst number for" + parts[1]);
            }
        }
        return 0;
    }

    // DOESNT CHECK POTIONS (independent of player)
    public static int getRawThirstValue(@NotNull Item item) {
        String[] parts = getItemConfigParts(item);

        if (parts != null && parts.length == 2){
            try{
                return GeneralUtils.clamp(-20, Integer.parseInt(parts[1]), 20);
            } catch(NumberFormatException e){
                System.err.println("Duned Mod Config Error: Invalid thirst number for" + parts[1]);
            }
        }
        return 0;
    }


    // CHECKS ITEMS+POTIONS (independent of player)
    public static int getRawThirstValue(@NotNull ItemStack item){
       if (item.isEmpty()) return 0;
       if (item.getItem() == Items.POTION){
           return getRawPotionThirstValue(item);
       }
       return getRawThirstValue(item.getItem());
    }


    // CHECKS ITEMS+POTIONS (dependent of player's stillsuit attachments)
    public static int getPlayerThirstValue(@NotNull Player player, @NotNull ItemStack item){
        int rawThirstValue = getRawThirstValue(item);
        StillsuitPlayer sPlayer = StillsuitPlayer.of(player);

        if (sPlayer.hasAttachment(StillsuitAttachmentItem.Attachment.WATER_FILTER)){
            return Math.max(0, rawThirstValue); // negates water loss
        }
        return rawThirstValue;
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