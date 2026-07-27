package com.antonyza.duned.features.transmutation.recipe.boiling;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.config.DunedConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.*;


// fetch all campfire cooking recipes and add them to boiling recipes but with half the cook time
@Mod.EventBusSubscriber(modid = DunedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class BoilingRecipesInit {

    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        if (!DunedConfig.INIT_BOILING_WITH_CAMPFIRE_RECIPES.get()) return;

        RecipeManager recipeManager = event.getServer().getRecipeManager();

        // Copy all existing recipes loaded in the game
        List<Recipe<?>> allRecipes = new ArrayList<>(recipeManager.getRecipes());

        // Track existing BoilingRecipe IDs so we don't overwrite custom JSON recipes
        Set<ResourceLocation> existingBoilingIds = new HashSet<>();
        for (BoilingRecipe recipe : recipeManager.getAllRecipesFor(BoilingRecipe.Type.INSTANCE)) {
            existingBoilingIds.add(recipe.getId());
        }

        // Fetch all Campfire Cooking recipes (vanilla + mods)
        List<CampfireCookingRecipe> campfireRecipes = recipeManager.getAllRecipesFor(RecipeType.CAMPFIRE_COOKING);

        // Add all non-existing ones
        int addedCount = 0;
        for (CampfireCookingRecipe campfireRecipe : campfireRecipes) {
            ResourceLocation origId = campfireRecipe.getId();

            // Unique ID for the converted recipe
            ResourceLocation boilingId = ResourceLocation.fromNamespaceAndPath(
                    DunedMod.MOD_ID,
                    "boiling/boiling_from_" + origId.getNamespace() + "_" + origId.getPath()
            );

            // Skip if a recipe with this ID already exists
            if (existingBoilingIds.contains(boilingId)) continue;

            // Half cook time (min 1 tick)
            int halfTicks = (int) Math.max(1.0, (double) campfireRecipe.getCookingTime() / 2.0);
            Ingredient input = campfireRecipe.getIngredients().get(0);
            ItemStack output = campfireRecipe.getResultItem(event.getServer().registryAccess());

            BoilingRecipe newRecipe = new BoilingRecipe(
                    boilingId,
                    halfTicks,
                    input,
                    output.copy(),
                    100, // min temperature
                    campfireRecipe.getExperience()
            );

            allRecipes.add(newRecipe);
            existingBoilingIds.add(boilingId);
            addedCount++;
        }

        recipeManager.replaceRecipes(allRecipes);
        DunedMod.LOGGER.info("Dynamically converted {} campfire recipes into boiling recipes!", addedCount);
    }
}
