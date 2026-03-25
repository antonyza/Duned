package com.antonyza.duned.plugin.jei;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.recipe.StillsuitRemovalRecipe;
import com.antonyza.duned.stillsuit.StillsuitItem;
import com.antonyza.duned.util.StillsuitUtils;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.tags.ITag;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@JeiPlugin
public class JEIRecipePlugin implements IModPlugin {

    @Override
    public @NotNull ResourceLocation getPluginUid(){
        return ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registration){
        // STILLSUIT REMOVAL RECIPE
        TagKey<Item> tagKey = ItemTags.create(ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "can_become_stillsuit"));
        ITag<Item> validArmors = Objects.requireNonNull(ForgeRegistries.ITEMS.tags()).getTag(tagKey);

        List<ItemStack> stillsuitInputs = new ArrayList<>();
        List<ItemStack> regularOutputs = new ArrayList<>();
        for (Item baseItem : validArmors){
            ItemStack regular = new ItemStack(baseItem);
            regularOutputs.add(regular);

            ItemStack stack = new ItemStack(baseItem);
            StillsuitItem stillsuit = StillsuitItem.tryMake(stack);
            if (stillsuit.canRemoveStillsuit()) stillsuitInputs.add(stack);
        }

        if (!stillsuitInputs.isEmpty()){
            Ingredient flint = Ingredient.of(Items.FLINT_AND_STEEL);

            List<CraftingRecipe> recipeList = new ArrayList<>();
            for (int i = 0; i < stillsuitInputs.size(); i++) {
                recipeList.add(new ShapelessRecipe(
                        ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "stillsuit_removal_" + i),
                        "duned:stillsuit_removal",
                        CraftingBookCategory.EQUIPMENT,
                        regularOutputs.get(i),
                        NonNullList.of(Ingredient.EMPTY, Ingredient.of(stillsuitInputs.get(i)), flint)
                ));
            }
            registration.addRecipes(RecipeTypes.CRAFTING, recipeList);
        }
    }
}
