package com.antonyza.duned.block.entity;

import com.mojang.datafixers.types.Type;
import com.antonyza.duned.DunedMod;
import com.antonyza.duned.block.ModBlocks;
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

    public static void register(IEventBus eventBus){
        BLOCK_ENTITIES.register(eventBus);
    }
}
