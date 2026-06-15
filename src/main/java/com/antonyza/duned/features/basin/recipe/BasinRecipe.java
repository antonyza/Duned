package com.antonyza.duned.features.basin.recipe;

import com.antonyza.duned.registry.ModRecipes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class BasinRecipe implements Recipe<Container> {
    private final ResourceLocation id;

    private final Block catalystBlock;
    private final List<Ingredient> itemInputs;
    private final List<Integer> itemCounts;
    private final FluidStack fluidInput;
    private final int requiredTemperature;

    // outputs (one of these will be empty)
    private final ItemStack itemOutput;
    private final FluidStack fluidOutput;
    private final int processingTime;

    public BasinRecipe(ResourceLocation id, Block catalystBlock, List<Ingredient> itemInputs, List<Integer> itemCounts, FluidStack fluidInput, int requiredTemperature, ItemStack itemOutput, FluidStack fluidOutput, int processingTime) {
        this.id = id;
        this.catalystBlock = catalystBlock;
        this.itemInputs = itemInputs;
        this.itemCounts = itemCounts;
        this.fluidInput = fluidInput;
        this.requiredTemperature = requiredTemperature;
        this.itemOutput = itemOutput;
        this.fluidOutput = fluidOutput;
        this.processingTime = processingTime;
    }

    public boolean matches(Block currentCatalyst, IItemHandler inventory, FluidStack currentFluid, int currentTemperature) {
        if (this.catalystBlock != currentCatalyst) return false;
        if (currentTemperature < this.requiredTemperature) return false;
        if (currentFluid.getAmount() < this.fluidInput.getAmount() || !currentFluid.isFluidEqual(this.fluidInput)) return false;

        // items present
        for (int i = 0; i < itemInputs.size(); i++) {
            Ingredient ingredient = itemInputs.get(i);
            int requiredCount = itemCounts.get(i);

            if (!hasIngredientInInventory(inventory, ingredient, requiredCount)) {
                return false;
            }
        }
        return true;
    }

    private boolean hasIngredientInInventory(IItemHandler inventory, Ingredient ingredient, int count) {
        int totalFound = 0;
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (ingredient.test(stack)) {
                totalFound += stack.getCount();
                if (totalFound >= count) return true;
            }
        }
        return false;
    }


    @Override public boolean matches(Container container, Level level) {
        return false;
    }
    @Override public @NotNull ItemStack assemble(@NotNull Container container, @NotNull RegistryAccess access) {
        return this.itemOutput.copy();
    }
    @Override public boolean canCraftInDimensions(int width, int height) {
        return true;
    }
    @Override public @NotNull ItemStack getResultItem(@NotNull RegistryAccess access) {
        return this.itemOutput;
    }
    @Override public @NotNull ResourceLocation getId() {
        return this.id;
    }
    @Override public @NotNull RecipeSerializer<?> getSerializer() {
        return ModRecipes.BASIN_SERIALIZER.get();
    }
    @Override public @NotNull RecipeType<?> getType() {
        return ModRecipes.BASIN_TYPE.get();
    }

    // --- Getters ---
    public Block getCatalystBlock() {
        return catalystBlock;
    }
    public List<Ingredient> getItemInputs() {
        return itemInputs;
    }
    public List<Integer> getItemCounts() {
        return itemCounts;
    }
    public FluidStack getFluidInput() {
        return fluidInput;
    }
    public int getRequiredTemperature() {
        return requiredTemperature;
    }
    public ItemStack getItemOutput() {
        return itemOutput.copy();
    }
    public FluidStack getFluidOutput() {
        return fluidOutput.copy();
    }
    public int getProcessingTime() {
        return processingTime;
    }
    public boolean isFluidOutputRecipe() {
        return !fluidOutput.isEmpty();
    }
}
