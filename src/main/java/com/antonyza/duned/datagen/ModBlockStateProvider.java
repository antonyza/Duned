package com.antonyza.duned.datagen;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.basin.block.BasinControllerBlock;
import com.antonyza.duned.features.campfirepot.block.BoilingPotBlock;
import com.antonyza.duned.features.campfirepot.block.CampfirePotBlock;
import com.antonyza.duned.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraftforge.client.model.generators.BlockModelBuilder;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;

public class ModBlockStateProvider extends BlockStateProvider {

    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, DunedMod.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        // simple blocks

        // SPICE SAND
        BlockModelBuilder oxidizedModel = models().withExistingParent("spice_sand_oxidized", modLoc("block/spice_sand"))
                .texture("sand", modLoc("block/spice_sand_oxidized"))
                .texture("overlay", modLoc("block/spice_sand_oxidized_overlay"));
        simpleBlock(ModBlocks.SPICE_SAND_OXIDIZED.get(), oxidizedModel);

        BlockModelBuilder waxedOxidizedModel = models().withExistingParent("waxed_spice_sand_oxidized", modLoc("block/spice_sand"))
                .texture("sand", modLoc("block/spice_sand_oxidized"))
                .texture("overlay", modLoc("block/spice_sand_oxidized_overlay"));
        simpleBlock(ModBlocks.WAXED_SPICE_SAND_OXIDIZED.get(), waxedOxidizedModel);

        BlockModelBuilder freshModel = models().withExistingParent("spice_sand_fresh", modLoc("block/spice_sand"))
                .texture("sand", modLoc("block/spice_sand_fresh"))
                .texture("overlay", modLoc("block/spice_sand_fresh_overlay"));
        simpleBlock(ModBlocks.SPICE_SAND_FRESH.get(), freshModel);

        BlockModelBuilder waxedFreshModel = models().withExistingParent("waxed_spice_sand_fresh", modLoc("block/spice_sand"))
                .texture("sand", modLoc("block/spice_sand_fresh"))
                .texture("overlay", modLoc("block/spice_sand_fresh_overlay"));
        simpleBlock(ModBlocks.WAXED_SPICE_SAND_FRESH.get(), waxedFreshModel);


        // SPICY CAMPFIRE
        ResourceLocation spicyLog = modLoc("block/spicy_campfire_log");
        ResourceLocation spicyLogLit = modLoc("block/spicy_campfire_log_lit");
        ResourceLocation spicyFire = modLoc("block/spicy_campfire_fire");

        BlockModelBuilder spicyCampfireOff = models().withExistingParent("spicy_campfire_off", mcLoc("block/campfire_off"))
                .texture("log", spicyLog)
                .texture("particle", spicyLog);
        BlockModelBuilder spicyCampfireOn =  models().withExistingParent("spicy_campfire", mcLoc("block/template_campfire"))
                .texture("fire", spicyFire)
                .texture("log", spicyLog)
                .texture("lit_log", spicyLogLit)
                .texture("particle", spicyLog)
                .renderType("cutout");

        getVariantBuilder(ModBlocks.SPICY_CAMPFIRE.get()).forAllStates(state -> {
            boolean lit = state.getValue(CampfireBlock.LIT);
            Direction facing = state.getValue(CampfireBlock.FACING);

            BlockModelBuilder model = lit ? spicyCampfireOn : spicyCampfireOff;

            return ConfiguredModel.builder()
                    .modelFile(model)
                    .rotationY((int) facing.toYRot())
                    .build();
        });

        // POT BLOCK MULTIPART
        ModelFile potModel = models().getExistingFile(modLoc("block/boiling_pot"));
        ModelFile potWater1 = createWaterModel("boiling_pot_water_1", 3f);
        ModelFile potWater2 = createWaterModel("boiling_pot_water_2", 5f);
        ModelFile potWater3 = createWaterModel("boiling_pot_water_3", 7f);

        var potBuilder = getMultipartBuilder(ModBlocks.BOILING_POT.get());
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int rotationY = (int) (dir.toYRot() + 90) % 360;
            potBuilder.part()
                    .modelFile(potModel)
                    .rotationY(rotationY)
                    .addModel()
                    .condition(BoilingPotBlock.FACING, dir)
                    .end();
        }
        potBuilder.part().modelFile(potWater1).addModel().condition(BoilingPotBlock.LEVEL, 1).end();
        potBuilder.part().modelFile(potWater2).addModel().condition(BoilingPotBlock.LEVEL, 2).end();
        potBuilder.part().modelFile(potWater3).addModel().condition(BoilingPotBlock.LEVEL, 3).end();


        // CAMPFIRE POT
        ResourceLocation vanillaLog = mcLoc("block/campfire_log");
        ResourceLocation vanillaLogLit = mcLoc("block/campfire_log_lit");
        ResourceLocation vanillaFire = mcLoc("block/campfire_fire");

        BlockModelBuilder spicyLitModel = models().withExistingParent("spicy_campfire_pot_lit", modLoc("block/template_campfire_pot"))
                .texture("log", spicyLog)
                .texture("lit_log", spicyLogLit)
                .texture("fire", spicyFire)
                .texture("particle", spicyLog);
        BlockModelBuilder spicyOffModel = models().withExistingParent("spicy_campfire_pot_off", modLoc("block/template_campfire_pot_off"))
                .texture("log", spicyLog)
                .texture("particle", spicyLog);

        BlockModelBuilder vanillaLitModel = models().withExistingParent("vanilla_campfire_pot_lit", modLoc("block/template_campfire_pot"))
                .texture("log", vanillaLog)
                .texture("lit_log", vanillaLogLit)
                .texture("fire", vanillaFire)
                .texture("particle", vanillaLog);
        BlockModelBuilder vanillaOffModel = models().withExistingParent("vanilla_campfire_pot_off", modLoc("block/template_campfire_pot_off"))
                .texture("log", vanillaLog)
                .texture("particle", vanillaLog);

        var campfirePotBuilder = getMultipartBuilder(ModBlocks.CAMPFIRE_POT.get());
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int rotationY = (int) (dir.toYRot());

            // Spicy Lit
            campfirePotBuilder.part().modelFile(spicyLitModel).rotationY(rotationY).addModel()
                    .condition(CampfirePotBlock.FACING, dir)
                    .condition(CampfirePotBlock.SPICY_FIRE, true)
                    .condition(CampfirePotBlock.LIT, true)
                    .end();

            // Spicy Off
            campfirePotBuilder.part().modelFile(spicyOffModel).rotationY(rotationY).addModel()
                    .condition(CampfirePotBlock.FACING, dir)
                    .condition(CampfirePotBlock.SPICY_FIRE, true)
                    .condition(CampfirePotBlock.LIT, false)
                    .end();

            // Vanilla Lit
            campfirePotBuilder.part().modelFile(vanillaLitModel).rotationY(rotationY).addModel()
                    .condition(CampfirePotBlock.FACING, dir)
                    .condition(CampfirePotBlock.SPICY_FIRE, false)
                    .condition(CampfirePotBlock.LIT, true)
                    .end();

            // Vanilla Off
            campfirePotBuilder.part().modelFile(vanillaOffModel).rotationY(rotationY).addModel()
                    .condition(CampfirePotBlock.FACING, dir)
                    .condition(CampfirePotBlock.SPICY_FIRE, false)
                    .condition(CampfirePotBlock.LIT, false)
                    .end();
        }


        // STILLSUIT UPGRADER
        ModelFile stillsuitUpgrader = new ModelFile.UncheckedModelFile(modLoc("block/stillsuit_upgrader"));
        horizontalBlock(ModBlocks.STILLSUIT_UPGRADER.get(), stillsuitUpgrader);



        // BASIN
        ResourceLocation mudBricks = mcLoc("block/mud_bricks");
        // controller
        ResourceLocation controllerTexture = modLoc("block/basin_controller");
        ResourceLocation controllerErrorTexture = modLoc("block/basin_controller_error");
        var controllerModel = models().orientable("basin_controller", mudBricks, controllerTexture, mudBricks);
        var controllerErrorModel = models().orientable("basin_controller_error", mudBricks, controllerErrorTexture, mudBricks);
        getVariantBuilder(ModBlocks.BASIN_CONTROLLER.get()).forAllStates(state -> {
            Direction facing = state.getValue(BasinControllerBlock.FACING);
            boolean error = state.getValue(BasinControllerBlock.ERROR);

            var selectedModel = error ? controllerErrorModel : controllerModel;
            int yRot = ((int) facing.toYRot() + 180) % 360;
            return ConfiguredModel.builder().modelFile(selectedModel).rotationY(yRot).build();
        });

        // port
        ResourceLocation portInput = modLoc("block/basin_port_input");
        ResourceLocation portOutput = modLoc("block/basin_port_output");
        var portModel = models().withExistingParent("basin_port", mcLoc("block/cube"))
                .texture("particle", mudBricks)
                .texture("north", portInput)
                .texture("south", portOutput)
                .texture("east", mudBricks)
                .texture("west", mudBricks)
                .texture("up", mudBricks)
                .texture("down", mudBricks);
        horizontalBlock(ModBlocks.BASIN_PORT.get(), portModel);

        // valve
        ResourceLocation valveInput = modLoc("block/basin_valve_input");
        ResourceLocation valveOutput = modLoc("block/basin_valve_output");
        var valveModel = models().withExistingParent("basin_valve", mcLoc("block/cube"))
                .texture("particle", mudBricks)
                .texture("north", valveInput)
                .texture("south", valveOutput)
                .texture("east", mudBricks)
                .texture("west", mudBricks)
                .texture("up", mudBricks)
                .texture("down", mudBricks);
        horizontalBlock(ModBlocks.BASIN_VALVE.get(), valveModel);




        // SOLAR
        ModelFile solarPanel = new ModelFile.UncheckedModelFile(modLoc("block/solar_panel"));
        horizontalBlock(ModBlocks.SOLAR_PANEL.get(), solarPanel);


    }


    private ModelFile createWaterModel(String name, float height) {
        return models().getBuilder(name)
                .texture("water", mcLoc("block/water_still"))
                .renderType("translucent")
                .element()
                .from(4, height, 4)
                .to(12, height, 12)
                .face(Direction.UP)
                .uvs(0, 0, 16, 16)
                .texture("#water")
                .tintindex(0)
                .end()
                .end();
    }
}
