package com.antonyza.duned.item;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Consumer;

public class ModFluids {
    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, DunedMod.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, DunedMod.MOD_ID);

    public static final RegistryObject<FluidType> SWEAT_TYPE = FLUID_TYPES.register("sweat_fluid", () -> new FluidType(
            FluidType.Properties.create()
                    .descriptionId("block.duned.sweat")
                    .fallDistanceModifier(0F)
                    .canExtinguish(true)
                    .density(900)
                    .viscosity(1200)
                    .temperature(310)
        ){
        @Override
        public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer){
            consumer.accept(new IClientFluidTypeExtensions() {
                private static final ResourceLocation STILL = ResourceLocation.withDefaultNamespace("block/water_still");
                private static final ResourceLocation FLOW = ResourceLocation.withDefaultNamespace("block/water_flow");

                @Override
                public ResourceLocation getStillTexture() {
                    return STILL;
                }
                @Override
                public ResourceLocation getFlowingTexture() {
                    return FLOW;
                }

                @Override
                public int getTintColor(){
                    return 0xFFFBFF98;
                }
            });
        }
    });

    public static final RegistryObject<FlowingFluid> SWEAT_SOURCE = FLUIDS.register("sweat_source",
            () -> new ForgeFlowingFluid.Source(ModFluids.SWEAT_PROPERTIES){
                @Override
                protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, Fluid fluid, Direction direction){
                    if (fluid.isSame(Fluids.WATER)){
                        return false;
                    }

                    return super.canBeReplacedWith(state, level, pos, fluid, direction);
                }
            });
    public static final RegistryObject<FlowingFluid> SWEAT_FLOWING = FLUIDS.register("sweat_flowing",
            () -> new ForgeFlowingFluid.Flowing(ModFluids.SWEAT_PROPERTIES){
                @Override
                protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, Fluid fluid, Direction direction){
                    if (fluid.isSame(Fluids.FLOWING_WATER)){
                        return false;
                    }
                    return super.canBeReplacedWith(state, level, pos, fluid, direction);
                }
            });

    public static final ForgeFlowingFluid.Properties SWEAT_PROPERTIES = new ForgeFlowingFluid.Properties(
            SWEAT_TYPE, SWEAT_SOURCE, SWEAT_FLOWING)
            .slopeFindDistance(4)
            .levelDecreasePerBlock(1)
            .block(ModBlocks.SWEAT_BLOCK)
            .bucket(ModItems.SWEAT_BUCKET);

    public static void register(IEventBus bus) {
        FLUID_TYPES.register(bus);
        FLUIDS.register(bus);
    }

}
