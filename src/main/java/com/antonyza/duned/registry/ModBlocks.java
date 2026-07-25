package com.antonyza.duned.registry;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.basin.block.BasinControllerBlock;
import com.antonyza.duned.features.basin.block.BasinPortBlock;
import com.antonyza.duned.features.basin.block.BasinValveBlock;
import com.antonyza.duned.features.campfirepot.block.BoilingPotBlock;
import com.antonyza.duned.features.campfirepot.block.CampfirePotBlock;
import com.antonyza.duned.features.solar.block.SolarPanelBlock;
import com.antonyza.duned.features.spice.block.SpiceSandBlock;
import com.antonyza.duned.features.campfirepot.block.SpicyCampfireBlock;
import com.antonyza.duned.features.stillsuit.block.StillsuitUpgraderBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, DunedMod.MOD_ID);

    public static final RegistryObject<LiquidBlock> SWEAT_BLOCK = BLOCKS.register("sweat_block",
            () -> new LiquidBlock(ModFluids.SWEAT_SOURCE, BlockBehaviour.Properties.copy(Blocks.WATER).noLootTable()));

    public static final RegistryObject<Block> SPICE_SAND_OXIDIZED = registerBlockAndItem("spice_sand_oxidized",
            () -> new SpiceSandBlock(true, false, BlockBehaviour.Properties.copy(Blocks.SAND).mapColor(MapColor.COLOR_ORANGE)));

    public static final RegistryObject<Block> SPICE_SAND_FRESH = registerBlockAndItem("spice_sand_fresh",
            () -> new SpiceSandBlock(false, false, BlockBehaviour.Properties.copy(Blocks.SAND).mapColor(MapColor.COLOR_PURPLE)));

    public static final RegistryObject<Block> WAXED_SPICE_SAND_OXIDIZED = registerBlockAndItem("waxed_spice_sand_oxidized",
            () -> new SpiceSandBlock(true, true, BlockBehaviour.Properties.copy(Blocks.SAND).mapColor(MapColor.COLOR_ORANGE)));

    public static final RegistryObject<Block> WAXED_SPICE_SAND_FRESH = registerBlockAndItem("waxed_spice_sand_fresh",
            () -> new SpiceSandBlock(false, true, BlockBehaviour.Properties.copy(Blocks.SAND).mapColor(MapColor.COLOR_PURPLE)));


    public static final RegistryObject<Block> SPICY_CAMPFIRE = registerBlockAndItem("spicy_campfire",
            () -> new SpicyCampfireBlock(true, 1, BlockBehaviour.Properties.copy(Blocks.CAMPFIRE).noOcclusion()));

    public static final RegistryObject<Block> BOILING_POT = registerBlockAndItem("boiling_pot",
            () -> new BoilingPotBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(0.5F, 6.0F)
                    .noOcclusion()
                    .sound(SoundType.LANTERN)));

    public static final RegistryObject<Block> CAMPFIRE_POT = registerBlockAndItem("campfire_pot",
            () -> new CampfirePotBlock(BlockBehaviour.Properties.copy(Blocks.CAMPFIRE).noOcclusion()));

    public static final RegistryObject<Block> STILLSUIT_UPGRADER = registerBlockAndItem("stillsuit_upgrader",
            () -> new StillsuitUpgraderBlock(BlockBehaviour.Properties.copy(Blocks.STONE_BRICKS).noOcclusion()));


    public static final RegistryObject<Block> BASIN_CONTROLLER = registerBlockAndItem("basin_controller",
            () -> new BasinControllerBlock(BlockBehaviour.Properties.copy(Blocks.MUD_BRICKS).noOcclusion()));

    public static final RegistryObject<Block> BASIN_PORT = registerBlockAndItem("basin_port",
            () -> new BasinPortBlock(BlockBehaviour.Properties.copy(Blocks.MUD_BRICKS).noOcclusion()));

    public static final RegistryObject<Block> BASIN_VALVE = registerBlockAndItem("basin_valve",
            () -> new BasinValveBlock(BlockBehaviour.Properties.copy(Blocks.MUD_BRICKS).noOcclusion()));


    public static final RegistryObject<Block> SOLAR_PANEL = registerBlockAndItem("solar_panel",
            () -> new SolarPanelBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).noOcclusion()));





    public static void register(IEventBus eventBus){
        BLOCKS.register(eventBus);
    }

    private static <T extends Block> RegistryObject<T> registerBlockAndItem(String name, Supplier<T> block){
        RegistryObject<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }
    private static <T extends Block> RegistryObject<Item> registerBlockItem(String name, RegistryObject<T> block) {
        return ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }
}
