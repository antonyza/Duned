package com.antonyza.duned.datagen;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.transmutation.ModStrands;
import com.antonyza.duned.features.transmutation.SpiceWeavingStrand;
import com.antonyza.duned.registry.ModItems;
import com.antonyza.duned.registry.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModItemTagProvider extends ItemTagsProvider {

    public ModItemTagProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider, CompletableFuture<TagLookup<Block>> blockTags, @Nullable ExistingFileHelper existingFileHelper) {
        super(packOutput, lookupProvider, blockTags, DunedMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider lookupProvider){
        var dustTag = ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "dusts"));
        var spiceDustTag = ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "dusts/spice"));
        this.tag(dustTag)
                .addTag(spiceDustTag);
        this.tag(spiceDustTag)
                .add(ModItems.SPICE_MELANGE_FRESH.get())
                .add(ModItems.SPICE_MELANGE_OXIDIZED.get());

        this.tag(Tags.Items.ARMORS).add(ModItems.STILLSUIT_HELMET.get(), ModItems.STILLSUIT_CHESTPLATE.get(), ModItems.STILLSUIT_LEGGINGS.get(), ModItems.STILLSUIT_BOOTS.get());
        this.tag(Tags.Items.ARMORS_HELMETS).add(ModItems.STILLSUIT_HELMET.get());
        this.tag(Tags.Items.ARMORS_CHESTPLATES).add(ModItems.STILLSUIT_CHESTPLATE.get());
        this.tag(Tags.Items.ARMORS_LEGGINGS).add(ModItems.STILLSUIT_LEGGINGS.get());
        this.tag(Tags.Items.ARMORS_BOOTS).add(ModItems.STILLSUIT_BOOTS.get());

        this.tag(ModTags.Items.CAN_BECOME_STILLSUIT).addTag(ItemTags.TRIMMABLE_ARMOR);
        this.tag(ModTags.Items.CAN_BECOME_STILLSUIT).add(ModItems.STILLSUIT_HELMET.get(), ModItems.STILLSUIT_CHESTPLATE.get(), ModItems.STILLSUIT_LEGGINGS.get(), ModItems.STILLSUIT_BOOTS.get());

        // --- SPICE WEAVING TAGS ---
        // WOOD STRAND
        TagKey<Item> woodCatalyst = ModStrands.WOOD.get().getCatalystTag();
        TagKey<Item> woodPool = ModStrands.WOOD.get().getItemPoolTag();
        this.tag(woodCatalyst)
                .addTag(ItemTags.LOGS)
                .addTag(ItemTags.PLANKS)
                .add(Items.STICK);
        this.tag(woodPool)
                .addTag(ItemTags.LOGS)
                .addTag(ItemTags.PLANKS)
                .add(Items.STICK, Items.BOWL, Items.WOODEN_SWORD, Items.WOODEN_PICKAXE, Items.WOODEN_AXE, Items.WOODEN_SHOVEL, Items.WOODEN_HOE, Items.LADDER, Items.OAK_DOOR);

        // OVERWORLD STRAND
        TagKey<Item> overworldCatalyst = ModStrands.OVERWORLD.get().getCatalystTag();
        TagKey<Item> overworldPool = ModStrands.OVERWORLD.get().getItemPoolTag();
        this.tag(overworldCatalyst)
                .addTag(ItemTags.DIRT)
                .add(Items.GRASS_BLOCK, Items.STONE, Items.COBBLESTONE, Items.MOSS_BLOCK);
        this.tag(overworldPool)
                .addTag(ItemTags.DIRT)
                .addTag(ItemTags.SAPLINGS)
                .addTag(ItemTags.LOGS)
                .add(Items.GRASS_BLOCK, Items.STONE, Items.COBBLESTONE, Items.MOSS_BLOCK, Items.GRAVEL, Items.SAND, Items.CLAY_BALL, Items.WHEAT_SEEDS);

        // FOOD STRAND
        TagKey<Item> foodCatalyst = ModStrands.FOOD.get().getCatalystTag();
        TagKey<Item> foodPool = ModStrands.FOOD.get().getItemPoolTag();
        this.tag(foodCatalyst)
                .add(Items.APPLE, Items.BREAD, Items.WHEAT, Items.CARROT, Items.POTATO, Items.SWEET_BERRIES, Items.COOKED_BEEF, Items.COOKED_PORKCHOP);
        this.tag(foodPool)
                .add(Items.APPLE, Items.BREAD, Items.CARROT, Items.POTATO, Items.BAKED_POTATO, Items.COOKED_BEEF, Items.COOKED_PORKCHOP, Items.COOKED_CHICKEN, Items.COOKED_MUTTON, Items.COOKED_COD, Items.COOKED_SALMON, Items.MELON_SLICE, Items.PUMPKIN_PIE, Items.MUSHROOM_STEW, Items.GOLDEN_APPLE);
    }
}
