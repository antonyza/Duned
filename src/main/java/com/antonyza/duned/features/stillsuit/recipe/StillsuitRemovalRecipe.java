package com.antonyza.duned.features.stillsuit.recipe;

import com.antonyza.duned.registry.ModRecipes;
import com.antonyza.duned.features.stillsuit.StillsuitItem;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class StillsuitRemovalRecipe extends CustomRecipe {

    public StillsuitRemovalRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer container, @NotNull Level level){
        boolean hasRemovableStillsuit = false;
        boolean hasFlintAndSteel = false;

        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) continue;

            if (StillsuitItem.of(stack).canRemoveStillsuit()){
                if (hasRemovableStillsuit) return false; // prevent >1 stillsuits
                hasRemovableStillsuit = true;
            }else if (stack.is(Items.FLINT_AND_STEEL)){
                if (hasFlintAndSteel) return false; // prevent >1 flint and steels
                hasFlintAndSteel = true;
            }else{
                return false;
            }
        }
        return hasRemovableStillsuit && hasFlintAndSteel;
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull CraftingContainer container, @NotNull RegistryAccess registryAccess) {
        ItemStack stillsuit = ItemStack.EMPTY;

        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (StillsuitItem.of(stack).canRemoveStillsuit()){
                stillsuit = stack;
                break;
            }
        }
        if (stillsuit.isEmpty()) return ItemStack.EMPTY;

        ItemStack result = stillsuit.copy();
        StillsuitItem.of(result).removeStillsuit();

        return result;
    }

    @Override
    public @NotNull NonNullList<ItemStack> getRemainingItems(@NotNull CraftingContainer container){
        NonNullList<ItemStack> remaining = NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < remaining.size(); i++){
            ItemStack stack = container.getItem(i);
            if (stack.is(Items.FLINT_AND_STEEL)){
                ItemStack flintAndSteel = stack.copy();
                flintAndSteel.setCount(1);

                boolean broke = flintAndSteel.hurt(1, RandomSource.create(), null);
                if (!broke){
                    remaining.set(i, flintAndSteel);
                }
            }else if (stack.hasCraftingRemainingItem()){
                remaining.set(i, stack.getCraftingRemainingItem());
            }
        }
        return remaining;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height){
        return width * height >= 2;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer(){
        return ModRecipes.STILLSUIT_REMOVAL.get();
    }
}
