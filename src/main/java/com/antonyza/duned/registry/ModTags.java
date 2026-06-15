package com.antonyza.duned.registry;

import com.antonyza.duned.DunedMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ModTags {

    public static class Blocks {
        public static final TagKey<Block> ALL_SAND_BLOCKS = BlockTags.create(ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "all_sand_blocks"));
        public static final TagKey<Block> CRAMPON_CLIMBABLE = BlockTags.create(ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "crampon_climbable"));
        public static final TagKey<Block> BASIN_BLOCKS = BlockTags.create(ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "basin_blocks"));
    }

    public static class Items {
        public static final TagKey<Item> CAN_BECOME_STILLSUIT = ItemTags.create(ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "can_become_stillsuit"));
    }
}
