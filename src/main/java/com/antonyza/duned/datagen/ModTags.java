package com.antonyza.duned.datagen;

import com.antonyza.duned.DunedMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ModTags {
    public static class Items {
        public static final TagKey<Item> CAN_BECOME_STILLSUIT = ItemTags.create(ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "can_become_stillsuit"));
    }
}
