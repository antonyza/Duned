package com.antonyza.duned.features.transmutation.recipe.spicebinding;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.registry.ModRecipes;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.RequirementsStrategy;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

public class SpiceBindingRecipeBuilder implements FinishedRecipe {
    private final ResourceLocation id;
    private final int ticksRequired;
    private final int minTemperature;
    private final float experienceGained;
    private final NonNullList<Ingredient> ingredients;
    private final ItemStack itemOutput;

    private final Advancement.Builder advancement = Advancement.Builder.advancement();
    private final String recipeName;

    private SpiceBindingRecipeBuilder(ResourceLocation id, int ticksRequired, int minTemperature, float experienceGained, NonNullList<Ingredient> ingredients, ItemStack itemOutput, String recipeName) {
        this.id = id;
        this.ticksRequired = ticksRequired;
        this.minTemperature = minTemperature;
        this.experienceGained = experienceGained;
        this.ingredients = ingredients;
        this.itemOutput = itemOutput;
        this.recipeName = recipeName;
    }

    public static SpiceBindingRecipeBuilder create(String recipeName, int ticksRequired, int minTemperature, float experienceGained, List<Ingredient> ingredients, ItemStack itemOutput) {
        if (ingredients.isEmpty() || ingredients.size() > SpiceBindingRecipe.MAX_INGREDIENTS) {
            throw new IllegalArgumentException("SpiceBindingRecipe requires between 1 and " + SpiceBindingRecipe.MAX_INGREDIENTS + " ingredients.");
        }

        NonNullList<Ingredient> ingredientList = NonNullList.create();
        for (Ingredient ing : ingredients) {
            if (!ing.isEmpty()) {
                ingredientList.add(ing);
            }
        }

        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "spice_binding/" + recipeName);
        return new SpiceBindingRecipeBuilder(id, ticksRequired, minTemperature, experienceGained, ingredientList, itemOutput, recipeName);
    }


    public SpiceBindingRecipeBuilder unlockedBy(String name, CriterionTriggerInstance trigger) {
        this.advancement.addCriterion(name, trigger);
        return this;
    }

    @Override
    public void serializeRecipeData(@NotNull JsonObject json) {
        json.addProperty("ticks_required", this.ticksRequired);
        json.addProperty("min_temperature", this.minTemperature);
        if (this.experienceGained > 0.0F) {
            json.addProperty("experience", this.experienceGained);
        }

        JsonArray ingredientsArray = new JsonArray();
        for (Ingredient ingredient : this.ingredients) {
            ingredientsArray.add(ingredient.toJson());
        }
        json.add("ingredients", ingredientsArray);

        JsonObject resultObj = new JsonObject();
        resultObj.addProperty("item", BuiltInRegistries.ITEM.getKey(this.itemOutput.getItem()).toString());
        if (this.itemOutput.getCount() > 1) {
            resultObj.addProperty("count", this.itemOutput.getCount());
        }
        json.add("result", resultObj);
    }

    @Override
    public @NotNull ResourceLocation getId() {
        return this.id;
    }

    @Override
    public @NotNull RecipeSerializer<?> getType() {
        return ModRecipes.SPICE_BINDING_SERIALIZER.get();
    }

    @Override
    public @Nullable JsonObject serializeAdvancement() {
        if (this.advancement.getCriteria().isEmpty()) {
            return null;
        }

        this.advancement.parent(ResourceLocation.withDefaultNamespace("recipes/root"))
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
                .rewards(AdvancementRewards.Builder.recipe(id))
                .requirements(RequirementsStrategy.OR);
        return this.advancement.serializeToJson();
    }

    @Override
    public @Nullable ResourceLocation getAdvancementId() {
        if (this.advancement.getCriteria().isEmpty()) {
            return null;
        }
        return ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "recipes/spice_binding/" + this.recipeName);
    }

    public void save(Consumer<FinishedRecipe> consumer) {
        consumer.accept(this);
    }
}
