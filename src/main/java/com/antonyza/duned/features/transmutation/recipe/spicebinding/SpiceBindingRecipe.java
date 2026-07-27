package com.antonyza.duned.features.transmutation.recipe.spicebinding;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.transmutation.TransmutationFluid;
import com.antonyza.duned.features.transmutation.recipe.AbstractTransmutationRecipe;
import com.antonyza.duned.features.transmutation.recipe.AbstractTransmutationRecipeSerializer;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.crafting.CraftingHelper;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class SpiceBindingRecipe extends AbstractTransmutationRecipe {
    public static final int MAX_INGREDIENTS = 3;
    
    private final NonNullList<Ingredient> ingredients;
    private final ItemStack result;

    protected SpiceBindingRecipe(ResourceLocation id, int ticksRequired, @NotNull NonNullList<@NotNull Ingredient> ingredients, @NotNull ItemStack result, int minTemperature, float experienceGained) {
        super(id, ticksRequired, TransmutationFluid.SPICE_RESIN, minTemperature, experienceGained);
        if (ingredients.isEmpty() || ingredients.size() > MAX_INGREDIENTS) {
            throw new IllegalArgumentException("SpiceBindingRecipe requires between 1 and 3 ingredients.");
        }
        this.ingredients = ingredients;
        this.result = result;
    }

    @Override
    public @NotNull NonNullList<@NotNull Ingredient> getIngredients() {
        return this.ingredients;
    }

    // check if items in container match the ingredients in any order they come
    @Override
    public boolean matches(@NotNull Container container, @NotNull Level level) {
        List<Ingredient> remainingIngredients = new ArrayList<>(this.ingredients);
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) continue; // ignore empty slots

            boolean matched = false;
            for (int j = 0; j < remainingIngredients.size(); j++) {
                if (remainingIngredients.get(j).test(stack)) {
                    remainingIngredients.remove(j);
                    matched = true;
                    break;
                }
            }

            // item in container that wasnt matched -> invalid
            if (!matched) {
                return false;
            }
        }

        return remainingIngredients.isEmpty();
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull Container container, @NotNull RegistryAccess registryAccess) {
        return this.result.copy();
    }

    @Override
    public @NotNull ItemStack getResultItem(@NotNull RegistryAccess registryAccess) {
        return this.result;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public @NotNull RecipeType<?> getType() {
        return Type.INSTANCE;
    }


    public static class Serializer extends AbstractTransmutationRecipeSerializer<SpiceBindingRecipe> {
        public static final Serializer INSTANCE = new SpiceBindingRecipe.Serializer();
        public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "spice_binding");

        @Override
        protected @NotNull SpiceBindingRecipe readFromJson(ResourceLocation recipeId, JsonObject json, int ticksRequired, int minTemperature, float experienceGained) {
            NonNullList<Ingredient> ingredients = NonNullList.create();
            if (json.has("ingredients")) {
                JsonArray jsonArray = GsonHelper.getAsJsonArray(json, "ingredients");
                for (int i = 0; i < jsonArray.size(); i++) {
                    Ingredient ing = Ingredient.fromJson(jsonArray.get(i));
                    if (!ing.isEmpty()) {
                        ingredients.add(ing);
                    }
                }
            } else if (json.has("ingredient")) {
                Ingredient ing = Ingredient.fromJson(json.get("ingredient"));
                if (!ing.isEmpty()) {
                    ingredients.add(ing);
                }
            }


            ItemStack result = CraftingHelper.getItemStack(GsonHelper.getAsJsonObject(json, "result"), true);

            return new SpiceBindingRecipe(recipeId, ticksRequired, ingredients, result, minTemperature, experienceGained);
        }

        @Override
        protected @NotNull SpiceBindingRecipe readFromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer, int ticksRequired, int minTemperature, float experienceGained) {
            int ingredientsCount = buffer.readVarInt();
            NonNullList<Ingredient> ingredients = NonNullList.create();
            for (int i = 0; i < ingredientsCount; i++) {
                ingredients.add(Ingredient.fromNetwork(buffer));
            }
            ItemStack result = buffer.readItem();

            return new SpiceBindingRecipe(recipeId, ticksRequired, ingredients, result, minTemperature, experienceGained);
        }

        @Override
        protected void writeToNetwork(FriendlyByteBuf buffer, SpiceBindingRecipe recipe) {
            // Write size and each ingredient
            buffer.writeVarInt(recipe.getIngredients().size());
            for (Ingredient ingredient : recipe.getIngredients()) {
                ingredient.toNetwork(buffer);
            }
            buffer.writeItem(recipe.result);
        }
    }


    public static class Type implements RecipeType<SpiceBindingRecipe> {
        private Type() { }
        public static final Type INSTANCE = new Type();
        public static final String ID = "spice_binding";
    }
}
