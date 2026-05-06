package com.antonyza.duned.datagen;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.block.ModBlocks;
import com.antonyza.duned.item.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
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
    }
}
