package com.antonyza.duned.features.transmutation.recipe;

import com.antonyza.duned.features.transmutation.AbstractTransmutationProcessorBlockEntity;
import com.antonyza.duned.features.transmutation.TransmutationFluid;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;


public abstract class AbstractTransmutationRecipe implements Recipe<Container> {
    protected final ResourceLocation id;
    protected final int ticksRequired;
    protected final TransmutationFluid fluidRequired;
    protected final int minTemperature;
    protected final float experienceGained;

    protected AbstractTransmutationRecipe(ResourceLocation id, int ticksRequired, TransmutationFluid fluidRequired, int minTemperature, float experienceGained) {
        this.id = id;
        this.ticksRequired = ticksRequired;
        this.fluidRequired = fluidRequired;
        this.minTemperature = minTemperature;
        this.experienceGained = experienceGained;
    }

    // does the transmutation processor have correct fluid, temperature and enough fluid?
    public boolean matchesEnvironment(@NotNull AbstractTransmutationProcessorBlockEntity be) {
        return be.getCurrentFluid() == fluidRequired && be.getIntTemperature() >= minTemperature && be.getFluidLevel() >= be.getFluidCost(fluidRequired);
    }


    public int getTicksRequired() {
        return this.ticksRequired;
    }

    public int getMinTemperature() {
        return this.minTemperature;
    }

    public TransmutationFluid getFluidRequired() {
        return this.fluidRequired;
    }

    public float getExperienceGained() {
        return this.experienceGained;
    }

    @Override
    public @NotNull ResourceLocation getId() {
        return this.id;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }




    @Override
    public abstract boolean matches(@NotNull Container container, @NotNull Level level);

    @Override
    public abstract @NotNull ItemStack assemble(@NotNull Container container, @NotNull RegistryAccess registryAccess);

    @Override
    public abstract @NotNull ItemStack getResultItem(@NotNull RegistryAccess registryAccess);

    @Override
    public abstract @NotNull RecipeSerializer<?> getSerializer();

    @Override
    public abstract @NotNull RecipeType<?> getType();
}
