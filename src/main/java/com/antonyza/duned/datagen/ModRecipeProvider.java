package com.antonyza.duned.datagen;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.transmutation.ModStrands;
import com.antonyza.duned.features.transmutation.SpiceWeavingStrand;
import com.antonyza.duned.features.transmutation.recipe.spicebinding.SpiceBindingRecipeBuilder;
import com.antonyza.duned.features.transmutation.recipe.spiceweaving.SpiceWeavingRecipe;
import com.antonyza.duned.features.transmutation.recipe.spiceweaving.SpiceWeavingRecipeBuilder;
import com.antonyza.duned.registry.ModBlocks;
import com.antonyza.duned.registry.ModItems;
import com.antonyza.duned.registry.ModRecipes;
import com.google.gson.JsonObject;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(PackOutput packOutput) {
        super(packOutput);
    }

    @Override
    protected void buildRecipes(@NotNull Consumer<FinishedRecipe> consumer){

        // SPICE SAND -> WAXED SPICE SAND
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.WAXED_SPICE_SAND_FRESH.get())
                .requires(ModBlocks.SPICE_SAND_FRESH.get())
                .requires(Items.HONEYCOMB)
                .unlockedBy("has_honeycomb", has(Items.HONEYCOMB))
                .unlockedBy("has_spice_sand_fresh", has(ModBlocks.SPICE_SAND_FRESH.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "waxed_spice_sand_fresh_from_honeycomb"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.WAXED_SPICE_SAND_OXIDIZED.get())
                .requires(ModBlocks.SPICE_SAND_OXIDIZED.get())
                .requires(Items.HONEYCOMB)
                .unlockedBy("has_honeycomb", has(Items.HONEYCOMB))
                .unlockedBy("has_spice_sand_oxidized", has(ModBlocks.SPICE_SAND_OXIDIZED.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "waxed_spice_sand_oxidized_from_honeycomb"));



        // STILLSUIT UPGRADE
        consumer.accept(new FinishedRecipe() {
            @Override
            public void serializeRecipeData(@NotNull JsonObject json) {
                // template
                json.add("template", Ingredient.of(ModItems.STILLSUIT_SMITHING_TEMPLATE.get()).toJson());

                // base
                JsonObject baseObj = new JsonObject();
                baseObj.addProperty("tag", "duned:can_become_stillsuit");
                json.add("base", baseObj);

                // addition
                json.add("addition", Ingredient.of(ModItems.SPICE_MELANGE_FRESH.get()).toJson());

                // result
                JsonObject resultObj = new JsonObject();
                resultObj.addProperty("item", "minecraft:barrier"); // dummy item (look assemble())
                json.add("result", resultObj);
            }

            @Override
            public @NotNull ResourceLocation getId() {
                return ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "stillsuit_upgrade");
            }

            @Override
            public @NotNull RecipeSerializer<?> getType() {
                return ModRecipes.STILLSUIT_UPGRADE_SERIALIZER.get();
            }

            @Override
            public @Nullable JsonObject serializeAdvancement() {
                return null;
            }

            @Override
            public @Nullable ResourceLocation getAdvancementId() {
                return null;
            }
        });

        // STILLSUIT REMOVAL
        SpecialRecipeBuilder.special(ModRecipes.STILLSUIT_REMOVAL.get()).save(consumer, DunedMod.MOD_ID + ":stillsuit_removal");


        // BOILING
//        BoilingRecipeBuilder.create(
//                "test",
//                100,
//                100,
//                Ingredient.of(Items.BEEF),
//                new ItemStack(Items.COOKED_BEEF, 1)
//        ).save(consumer);

        // SPICE BINDING
        SpiceBindingRecipeBuilder.create(
                "test",
                100,
                300,
                1.0F,
                List.of(Ingredient.of(Items.CACTUS), Ingredient.of(Items.SLIME_BALL)),
                new ItemStack(Items.SLIME_BALL, 2)
        ).save(consumer);

        // SPICE WEAVING
        SpiceWeavingRecipeBuilder.create(
                "wood_strand",
                200,
                300,
                1.0F,
                Ingredient.of(ModStrands.WOOD.get().getCatalystTag()),
                ModStrands.WOOD.get()
        ).save(consumer);

        SpiceWeavingRecipeBuilder.create(
                "overworld_strand",
                200,
                300,
                1.0F,
                Ingredient.of(ModStrands.OVERWORLD.get().getCatalystTag()),
                ModStrands.OVERWORLD.get()
        ).save(consumer);

        SpiceWeavingRecipeBuilder.create(
                "food_strand",
                200,
                300,
                1.0F,
                Ingredient.of(ModStrands.FOOD.get().getCatalystTag()),
                ModStrands.FOOD.get()
        ).save(consumer);
    }
}
