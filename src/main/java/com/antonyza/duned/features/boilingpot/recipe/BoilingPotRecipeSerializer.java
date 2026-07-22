package com.antonyza.duned.features.boilingpot.recipe;

import com.antonyza.duned.features.boilingpot.BoilingPotFluid;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class BoilingPotRecipeSerializer implements RecipeSerializer<BoilingPotRecipe> {
    public static final BoilingPotRecipeSerializer INSTANCE = new BoilingPotRecipeSerializer();

    @Override
    public @NotNull BoilingPotRecipe fromJson(@NotNull ResourceLocation recipeId, @NotNull JsonObject json) {
        Ingredient input = Ingredient.fromJson(json.get("input"));

        String fluidString = GsonHelper.getAsString(json, "required_fluid", "purified_water");
        BoilingPotFluid requiredFluid = BoilingPotFluid.valueOf(fluidString.toUpperCase());

        ItemStack resultItem = ItemStack.EMPTY;
        if (json.has("result_item")) {
            resultItem = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result_item"));
        }

        BoilingPotFluid resultFluid = null;
        if (json.has("result_fluid")) {
            String fluidOutStr = GsonHelper.getAsString(json, "result_fluid");
            resultFluid = BoilingPotFluid.valueOf(fluidOutStr.toUpperCase());
        }

        // recipe must have exatcly one of the two output options
        if (resultItem.isEmpty() && resultFluid == null) {
            throw new JsonSyntaxException("A boiling pot recipe must define either 'result_item' or 'result_fluid'");
        }
        if (!resultItem.isEmpty() && resultFluid != null) {
            throw new JsonSyntaxException("A boiling pot recipe cannot define both 'result_item' and 'result_fluid'");
        }

        return new BoilingPotRecipe(recipeId, input, requiredFluid, resultItem, resultFluid);
    }

    @Override
    public @Nullable BoilingPotRecipe fromNetwork(@NotNull ResourceLocation recipeId, @NotNull FriendlyByteBuf buffer) {
        Ingredient input = Ingredient.fromNetwork(buffer);
        BoilingPotFluid requiredFluid = buffer.readEnum(BoilingPotFluid.class);
        ItemStack resultItem = buffer.readItem();

        boolean hasFluidOutput = buffer.readBoolean();
        BoilingPotFluid resultFluid = hasFluidOutput ? buffer.readEnum(BoilingPotFluid.class) : null;

        return new BoilingPotRecipe(recipeId, input, requiredFluid, resultItem, resultFluid);
    }

    @Override
    public void toNetwork(@NotNull FriendlyByteBuf buffer, @NotNull BoilingPotRecipe recipe) {
        recipe.getInput().toNetwork(buffer);
        buffer.writeEnum(recipe.getRequiredFluid());
        buffer.writeItem(recipe.getResultItem(null));

        boolean hasFluidOutput = recipe.hasFluidOutput();
        buffer.writeBoolean(hasFluidOutput);
        if (hasFluidOutput) {
            buffer.writeEnum(recipe.getFluidOutput());
        }
    }
}
