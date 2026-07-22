package com.antonyza.duned.features.boilingpot.recipe;

import com.antonyza.duned.features.boilingpot.BoilingPotFluid;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class BoilingPotRecipe implements Recipe<SimpleContainer> {
    private final ResourceLocation id;
    private final Ingredient input;
    private final BoilingPotFluid requiredFluid;
    private final ItemStack itemOutput;
    private final BoilingPotFluid fluidOutput;

    public BoilingPotRecipe(ResourceLocation id, Ingredient input, BoilingPotFluid requiredFluid, ItemStack itemOutput, @Nullable BoilingPotFluid fluidOutput) {
        this.id = id;
        this.input = input;
        this.requiredFluid = requiredFluid;
        this.itemOutput = itemOutput;
        this.fluidOutput = fluidOutput;
    }

    @Override
    public boolean matches(SimpleContainer container, @NotNull Level level) {
        return input.test(container.getItem(0));
    }

    public BoilingPotFluid getRequiredFluid() {
        return requiredFluid;
    }

    public Ingredient getInput() {
        return input;
    }

    public boolean hasFluidOutput() {
        return this.fluidOutput != null && this.fluidOutput != BoilingPotFluid.EMPTY;
    }

    public BoilingPotFluid getFluidOutput() {
        return this.fluidOutput;
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull SimpleContainer container, @NotNull RegistryAccess registryAccess) {
        return itemOutput.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public @NotNull ItemStack getResultItem(@NotNull RegistryAccess registryAccess) {
        return itemOutput.copy();
    }

    @Override
    public @NotNull ResourceLocation getId() {
        return id;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return BoilingPotRecipeSerializer.INSTANCE;
    }

    @Override
    public @NotNull RecipeType<?> getType() {
        return Type.INSTANCE;
    }

    public static class Type implements RecipeType<BoilingPotRecipe> {
        private Type() { }
        public static final Type INSTANCE = new Type();
        public static final String ID = "pot_boiling";
    }
}
