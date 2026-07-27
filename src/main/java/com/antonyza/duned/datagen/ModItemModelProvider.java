package com.antonyza.duned.datagen;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.registry.ModBlocks;
import com.antonyza.duned.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.model.generators.ItemModelBuilder;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;

public class ModItemModelProvider extends ItemModelProvider {

    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, DunedMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        // FLAT TEXTURE ITEMS
        simpleItem(ModItems.SPICE_MELANGE_FRESH);
        simpleItem(ModItems.SPICE_MELANGE_OXIDIZED);
        simpleItem(ModItems.SPICY_STEW_FRESH);
        simpleItem(ModItems.PURIFIED_WATER_BOTTLE);
        simpleItemFromBlock(ModBlocks.SPICY_CAMPFIRE);
        simpleItem(ModItems.STILLSUIT_BOOTS);
        simpleItem(ModItems.STILLSUIT_LEGGINGS);
        simpleItem(ModItems.STILLSUIT_CHESTPLATE);
        simpleItem(ModItems.STILLSUIT_HELMET);
        simpleItem(ModItems.STILLSUIT_SMITHING_TEMPLATE);
        simpleItem(ModItems.STILLSUIT_UPGRADE_TEMPLATE);
        simpleItem(ModItems.STILLSUIT_UPGRADE_PERCENTAGE_IRON);
        simpleItem(ModItems.STILLSUIT_UPGRADE_PERCENTAGE_GOLD);
        simpleItem(ModItems.STILLSUIT_UPGRADE_PERCENTAGE_DIAMOND);
        simpleItem(ModItems.STILLSUIT_UPGRADE_PERCENTAGE_NETHERITE);
        simpleItem(ModItems.STILLSUIT_UPGRADE_WATER_CAPACITY_IRON);
        simpleItem(ModItems.STILLSUIT_UPGRADE_WATER_CAPACITY_GOLD);
        simpleItem(ModItems.STILLSUIT_UPGRADE_WATER_CAPACITY_DIAMOND);
        simpleItem(ModItems.STILLSUIT_UPGRADE_WATER_CAPACITY_NETHERITE);
        simpleItem(ModItems.STILLSUIT_UPGRADE_TIME_REDUCTION_IRON);
        simpleItem(ModItems.STILLSUIT_UPGRADE_TIME_REDUCTION_GOLD);
        simpleItem(ModItems.STILLSUIT_UPGRADE_TIME_REDUCTION_DIAMOND);
        simpleItem(ModItems.STILLSUIT_UPGRADE_TIME_REDUCTION_NETHERITE);
        simpleItem(ModItems.STILLSUIT_UPGRADE_BONUS_QUENCH_PERCENTAGE);
        simpleItem(ModItems.STILLSUIT_ATTACHMENT_STILLTUBE);
        simpleItem(ModItems.STILLSUIT_ATTACHMENT_STILLHOOD);
        simpleItem(ModItems.STILLSUIT_ATTACHMENT_HEATSINK);
        simpleItem(ModItems.STILLSUIT_ATTACHMENT_WATER_FILTER);
        simpleItem(ModItems.STILLSUIT_ATTACHMENT_STILLAID);
        simpleItem(ModItems.STILLSUIT_ATTACHMENT_STILLPADS);
        simpleItem(ModItems.STILLSUIT_ATTACHMENT_CRAMPONS);
        simpleItem(ModItems.STILLSUIT_ATTACHMENT_KINETIC_SOLES);
        simpleItem(ModItems.SOLAR_WAND);
        simpleItem(ModItems.SPICE_MASS);

        simpleBlockItem(ModBlocks.STILLSUIT_UPGRADER);

        simpleBlockItem(ModBlocks.BASIN_PORT);
        simpleBlockItem(ModBlocks.BASIN_VALVE);

        simpleBlockItem(ModBlocks.SPICE_SAND_OXIDIZED);
        simpleBlockItem(ModBlocks.WAXED_SPICE_SAND_OXIDIZED);
        simpleBlockItem(ModBlocks.SPICE_SAND_FRESH);
        simpleBlockItem(ModBlocks.WAXED_SPICE_SAND_FRESH);


        withExistingParent(ModBlocks.BASIN_CONTROLLER.getId().getPath(), modLoc("block/basin_controller"));

        // 2 LAYER TEXTURE ITEMS
        withExistingParent(ModItems.SWEAT_BUCKET.getId().getPath(), mcLoc("item/generated"))
                .texture("layer0", mcLoc("item/bucket"))
                .texture("layer1", modLoc("item/sweat_bucket"));


        // BOILING POT MODEL (Levels 0-3)
        getBuilder("boiling_pot")
                .parent(getExistingFile(modLoc("block/boiling_pot"))) // Default (0)
                .override()
                .predicate(ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "water_level"), 1)
                .model(new ModelFile.UncheckedModelFile(modLoc("item/boiling_pot_water_1")))
                .end()
                .override()
                .predicate(ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "water_level"), 2)
                .model(new ModelFile.UncheckedModelFile(modLoc("item/boiling_pot_water_2")))
                .end()
                .override()
                .predicate(ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "water_level"), 3)
                .model(new ModelFile.UncheckedModelFile(modLoc("item/boiling_pot_water_3")))
                .end();

        // CAMPFIRE POT
        getBuilder(ModBlocks.CAMPFIRE_POT.getId().getPath())
                .parent(new ModelFile.UncheckedModelFile(modLoc("block/vanilla_campfire_pot_off")));
    }




    private ItemModelBuilder simpleItem(RegistryObject<Item> item) {
        String path = item.getId().getPath();

        return withExistingParent(path, mcLoc("item/generated")).texture("layer0", modLoc("item/" + path));
    }

    private ItemModelBuilder simpleItemFromBlock(RegistryObject<Block> block) {
        String path = block.getId().getPath();

        return withExistingParent(path, mcLoc("item/generated")).texture("layer0", modLoc("item/" + path));
    }

    private ItemModelBuilder simpleBlockItem(RegistryObject<Block> block){
        String path = block.getId().getPath();

        return withExistingParent(path, modLoc("block/" + path));
    }
}
