package com.antonyza.duned.datagen;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.block.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagProvider extends BlockTagsProvider {

    public ModBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, DunedMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.BOILING_POT.get());

        this.tag(BlockTags.MINEABLE_WITH_AXE)
                .add(ModBlocks.SPICY_CAMPFIRE.get())
                .add(ModBlocks.CAMPFIRE_POT.get());

        this.tag(BlockTags.CAMPFIRES)
                .add(ModBlocks.SPICY_CAMPFIRE.get());
    }
}
