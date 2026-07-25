package com.antonyza.duned.features.transmutation.recipe;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.transmutation.TransmutationFluid;
import com.antonyza.duned.registry.ModRecipes;
import com.google.gson.JsonObject;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.RequirementsStrategy;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public class BoilingRecipeBuilder implements FinishedRecipe {
    private final ResourceLocation id;
    private final int ticksRequired;
    private final Ingredient itemInput;
    private final ItemStack itemOutput;
    private final int minTemperature;
    private final int fluidLevelsConsumed;
    private final Advancement.Builder advancement = Advancement.Builder.advancement();
    private final String recipeName;

    private BoilingRecipeBuilder(ResourceLocation id, int ticksRequired, Ingredient itemInput, ItemStack itemOutput, int minTemperature, int fluidLevelsConsumed, String recipeName) {
        this.id = id;
        this.ticksRequired = ticksRequired;
        this.itemInput = itemInput;
        this.itemOutput = itemOutput;
        this.minTemperature = minTemperature;
        this.fluidLevelsConsumed = fluidLevelsConsumed;
        this.recipeName = recipeName;
    }

    public static BoilingRecipeBuilder create(String recipeName, int ticksRequired, Ingredient itemInput, ItemStack itemOutput, int minTemperature, int fluidLevelsConsumed) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, recipeName);
        return new BoilingRecipeBuilder(id, ticksRequired, itemInput, itemOutput, minTemperature, fluidLevelsConsumed, recipeName);
    }


    public BoilingRecipeBuilder unlockedBy(String name, CriterionTriggerInstance trigger) {
        this.advancement.addCriterion(name, trigger);
        return this;
    }

    @Override
    public void serializeRecipeData(@NotNull JsonObject json) {
        json.addProperty("ticks_required", this.ticksRequired);
        json.addProperty("min_temperature", this.minTemperature);
        json.addProperty("fluid_levels_consumed", this.fluidLevelsConsumed);
        json.add("ingredient", this.itemInput.toJson());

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
        return ModRecipes.BOILING_SERIALIZER.get();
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