package com.antonyza.duned.features.boilingpot.recipe;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.boilingpot.BoilingPotFluid;
import com.antonyza.duned.registry.ModRecipes;
import com.google.gson.JsonObject;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.RequirementsStrategy;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public class BoilingPotRecipeBuilder implements FinishedRecipe {
    private final ResourceLocation id;
    private final BoilingPotFluid requiredFluid;
    private final Ingredient input;
    private final ItemStack resultItem;
    private final BoilingPotFluid resultFluid;
    private final Advancement.Builder advancement = Advancement.Builder.advancement();
    private final String recipeName;

    private BoilingPotRecipeBuilder(ResourceLocation id, BoilingPotFluid requiredFluid, Ingredient input, @Nullable ItemStack resultItem, @Nullable BoilingPotFluid resultFluid, String recipeName) {
        this.id = id;
        this.requiredFluid = requiredFluid;
        this.input = input;
        this.resultItem = resultItem != null ? resultItem : ItemStack.EMPTY;
        this.resultFluid = resultFluid;
        this.recipeName = recipeName;
    }

    // For item output
    public static BoilingPotRecipeBuilder forItem(String recipeName, BoilingPotFluid requiredFluid, Ingredient input, ItemStack result) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, recipeName);
        return new BoilingPotRecipeBuilder(id, requiredFluid, input, result, null, recipeName);
    }

    // For fluid transformation
    public static BoilingPotRecipeBuilder forFluid(String recipeName, BoilingPotFluid requiredFluid, Ingredient input, BoilingPotFluid resultFluid) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, recipeName);
        return new BoilingPotRecipeBuilder(id, requiredFluid, input, null, resultFluid, recipeName);
    }

    public BoilingPotRecipeBuilder unlockedBy(String name, CriterionTriggerInstance trigger) {
        this.advancement.addCriterion(name, trigger);
        return this;
    }

    @Override
    public void serializeRecipeData(@NotNull JsonObject json) {
        json.addProperty("required_fluid", requiredFluid.getSerializedName());
        json.add("input", input.toJson());

        if (!resultItem.isEmpty()) {
            JsonObject resultObj = new JsonObject();
            resultObj.addProperty("item", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(resultItem.getItem()).toString());
            if (resultItem.getCount() > 1) {
                resultObj.addProperty("count", resultItem.getCount());
            }
            json.add("result_item", resultObj);
        } else if (resultFluid != null) {
            json.addProperty("result_fluid", resultFluid.getSerializedName());
        }
    }

    @Override
    public @NotNull ResourceLocation getId() {
        return this.id;
    }

    @Override
    public @NotNull RecipeSerializer<?> getType() {
        return ModRecipes.BOILING_POT_SERIALIZER.get();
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
        return ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "recipes/boiling/" + this.recipeName);
    }

    public void save(Consumer<FinishedRecipe> consumer) {
        consumer.accept(this);
    }
}