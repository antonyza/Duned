package com.antonyza.duned.datagen;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.block.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import vectorwing.farmersdelight.common.tag.ForgeTags;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagProvider extends BlockTagsProvider {

    public ModBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, DunedMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.BOILING_POT.get())
                .add(ModBlocks.STILLSUIT_UPGRADER.get());

        this.tag(BlockTags.MINEABLE_WITH_AXE)
                .add(ModBlocks.SPICY_CAMPFIRE.get())
                .add(ModBlocks.CAMPFIRE_POT.get());

        this.tag(BlockTags.MINEABLE_WITH_SHOVEL)
                .add(ModBlocks.SPICE_SAND_OXIDIZED.get())
                .add(ModBlocks.WAXED_SPICE_SAND_OXIDIZED.get())
                .add(ModBlocks.SPICE_SAND_FRESH.get())
                .add(ModBlocks.WAXED_SPICE_SAND_FRESH.get());

        this.tag(BlockTags.CAMPFIRES)
                .add(ModBlocks.SPICY_CAMPFIRE.get());

        var oresTag = BlockTags.create(ResourceLocation.fromNamespaceAndPath("forge", "ores"));
        var oreRatesSingularTag = BlockTags.create(ResourceLocation.fromNamespaceAndPath("forge", "ore_rates/singular"));
        var oresInGroundTag = BlockTags.create(ResourceLocation.fromNamespaceAndPath("forge", "ores_in_ground/sand"));
        var spiceOresTag = BlockTags.create(ResourceLocation.fromNamespaceAndPath("forge", "ores/spice"));
        this.tag(oresTag)
                .addTag(spiceOresTag);
        this.tag(oreRatesSingularTag)
                .addTag(spiceOresTag);
        this.tag(oresInGroundTag)
                .addTag(spiceOresTag);
        this.tag(spiceOresTag)
                .add(ModBlocks.SPICE_SAND_FRESH.get())
                .add(ModBlocks.SPICE_SAND_OXIDIZED.get());


        this.tag(ModTags.Blocks.ALL_SAND_BLOCKS).addTag(BlockTags.SAND);
        this.tag(ModTags.Blocks.ALL_SAND_BLOCKS).add(
                        Blocks.SANDSTONE,
                        Blocks.CHISELED_SANDSTONE,
                        Blocks.CUT_SANDSTONE,
                        Blocks.SMOOTH_SANDSTONE,

                        Blocks.RED_SANDSTONE,
                        Blocks.CHISELED_RED_SANDSTONE,
                        Blocks.CUT_RED_SANDSTONE,
                        Blocks.SMOOTH_RED_SANDSTONE,

                        Blocks.SANDSTONE_STAIRS,
                        Blocks.SMOOTH_SANDSTONE_STAIRS,

                        Blocks.RED_SANDSTONE_STAIRS,
                        Blocks.SMOOTH_RED_SANDSTONE_STAIRS,

                        Blocks.SANDSTONE_SLAB,
                        Blocks.CUT_SANDSTONE_SLAB,
                        Blocks.SMOOTH_SANDSTONE_SLAB,

                        Blocks.RED_SANDSTONE_SLAB,
                        Blocks.CUT_RED_SANDSTONE_SLAB,
                        Blocks.SMOOTH_RED_SANDSTONE_SLAB,

                        Blocks.SANDSTONE_WALL,
                        Blocks.RED_SANDSTONE_WALL,

                        ModBlocks.SPICE_SAND_FRESH.get(),
                        ModBlocks.WAXED_SPICE_SAND_FRESH.get(),
                        ModBlocks.SPICE_SAND_OXIDIZED.get(),
                        ModBlocks.WAXED_SPICE_SAND_OXIDIZED.get()
                );

        this.tag(ModTags.Blocks.CRAMPON_CLIMBABLE).addTag(ModTags.Blocks.ALL_SAND_BLOCKS);


        var glassTags = BlockTags.create(ResourceLocation.fromNamespaceAndPath("forge", "glass"));
        this.tag(ModTags.Blocks.BASIN_BLOCKS).addTag(glassTags);
        this.tag(ModTags.Blocks.BASIN_BLOCKS).add(Blocks.MUD_BRICKS, ModBlocks.BASIN_CONTROLLER.get(), ModBlocks.BASIN_PORT.get(), ModBlocks.BASIN_VALVE.get());
    }
}
