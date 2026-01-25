package com.antonyza.duned.item;

import com.antonyza.duned.DunedMod;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, DunedMod.MOD_ID);

    public static final RegistryObject<LiquidBlock> SWEAT_BLOCK = BLOCKS.register("sweat_block",
            () -> new LiquidBlock(ModFluids.SWEAT_SOURCE, BlockBehaviour.Properties.copy(Blocks.WATER).noLootTable()));

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
