package com.antonyza.duned.registry;

import com.antonyza.duned.features.basin.block.entity.BasinControllerBlockEntity;
import com.antonyza.duned.features.campfirepot.block.entity.CampfirePotBlockEntity;
import com.antonyza.duned.features.campfirepot.block.entity.SpicyCampfireBlockEntity;
import com.antonyza.duned.features.solar.block.entity.SolarPanelBlockEntity;
import com.antonyza.duned.features.stillsuit.block.entity.StillsuitUpgraderBlockEntity;
import com.mojang.datafixers.types.Type;
import com.antonyza.duned.DunedMod;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, DunedMod.MOD_ID);

    public static final RegistryObject<BlockEntityType<SpicyCampfireBlockEntity>> SPICY_CAMPFIRE_BE =
            BLOCK_ENTITIES.register("spicy_campfire_be", () ->
                    BlockEntityType.Builder.of(SpicyCampfireBlockEntity::new, ModBlocks.SPICY_CAMPFIRE.get()).build((Type<?>) null));

    public static final RegistryObject<BlockEntityType<CampfirePotBlockEntity>> SPICY_CAMPFIRE_POT_BE =
            BLOCK_ENTITIES.register("spicy_campfire_pot_be", () ->
                    BlockEntityType.Builder.of(CampfirePotBlockEntity::new, ModBlocks.CAMPFIRE_POT.get()).build((Type<?>) null));

    public static final RegistryObject<BlockEntityType<StillsuitUpgraderBlockEntity>> STILLSUIT_UPGRADER_BE =
            BLOCK_ENTITIES.register("stillsuit_upgrader_be", () ->
                    BlockEntityType.Builder.of(StillsuitUpgraderBlockEntity::new, ModBlocks.STILLSUIT_UPGRADER.get()).build((Type<?>) null));

    public static final RegistryObject<BlockEntityType<BasinControllerBlockEntity>> BASIN_CONTROLLER_BE =
            BLOCK_ENTITIES.register("basin_controller_be", () ->
                    BlockEntityType.Builder.of(BasinControllerBlockEntity::new, ModBlocks.BASIN_CONTROLLER.get()).build((Type<?>) null));

    public static final RegistryObject<BlockEntityType<SolarPanelBlockEntity>> SOLAR_PANEL_BE =
            BLOCK_ENTITIES.register("solar_panel_be", () ->
                    BlockEntityType.Builder.of(SolarPanelBlockEntity::new, ModBlocks.SOLAR_PANEL.get()).build((Type<?>) null));

    public static void register(IEventBus eventBus){
        BLOCK_ENTITIES.register(eventBus);
    }
}
