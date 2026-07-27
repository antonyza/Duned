package com.antonyza.duned.features.transmutation.recipe.spiceweaving;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.transmutation.SpiceWeavingStrand;
import com.antonyza.duned.features.transmutation.recipe.boiling.BoilingRecipeBuilder;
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
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.function.Consumer;

public class SpiceWeavingRecipeBuilder implements FinishedRecipe {
    private final ResourceLocation id;
    private final int ticksRequired;
    private final int minTemperature;
    private final float experienceGained;
    private final Ingredient catalyst;
    private final SpiceWeavingStrand resultStrand;

    private final Advancement.Builder advancement = Advancement.Builder.advancement();
    private final String recipeName;

    private SpiceWeavingRecipeBuilder(ResourceLocation id, int ticksRequired, int minTemperature, float experienceGained, @NotNull Ingredient catalyst, @NotNull SpiceWeavingStrand resultStrand, String recipeName) {
        this.id = id;
        this.ticksRequired = ticksRequired;
        this.minTemperature = minTemperature;
        this.experienceGained = experienceGained;

        if (catalyst.isEmpty()) {
            throw new IllegalArgumentException("Cannot create spice weaving recipe '" + id + "' with an empty catalyst!");
        }
        this.catalyst = Objects.requireNonNull(catalyst, "Catalyst cannot be null");
        this.resultStrand = Objects.requireNonNull(resultStrand, "Result strand cannot be null");
        this.recipeName = recipeName;
    }

    public static SpiceWeavingRecipeBuilder create(String recipeName, int ticksRequired, int minTemperature, float experienceGained, @NotNull Ingredient catalyst, @NotNull SpiceWeavingStrand resultStrand) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "spice_weaving/" + recipeName);
        return new SpiceWeavingRecipeBuilder(id, ticksRequired, minTemperature, experienceGained, catalyst, resultStrand, recipeName);
    }


    public SpiceWeavingRecipeBuilder unlockedBy(String name, CriterionTriggerInstance trigger) {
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
        json.add("catalyst", this.catalyst.toJson());
        json.addProperty("strand", this.resultStrand.getSerializedName());
    }

    @Override
    public @NotNull ResourceLocation getId() {
        return this.id;
    }

    @Override
    public @NotNull RecipeSerializer<?> getType() {
        return ModRecipes.SPICE_WEAVING_SERIALIZER.get();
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
        return ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "recipes/spice_weaving/" + this.recipeName);
    }

    public void save(Consumer<FinishedRecipe> consumer) {
        consumer.accept(this);
    }
}
