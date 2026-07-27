package com.antonyza.duned.features.transmutation.recipe.boiling;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.transmutation.TransmutationFluid;
import com.antonyza.duned.features.transmutation.recipe.AbstractTransmutationRecipe;
import com.antonyza.duned.features.transmutation.recipe.AbstractTransmutationRecipeSerializer;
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

public class BoilingRecipe extends AbstractTransmutationRecipe {
    private final Ingredient ingredient;
    private final ItemStack result;

    public BoilingRecipe(ResourceLocation id, int ticksRequired, @NotNull Ingredient ingredient, @NotNull ItemStack result, int minTemperature, float experienceGained) {
        super(id, ticksRequired, TransmutationFluid.PURIFIED_WATER, minTemperature, experienceGained);
        this.ingredient = ingredient;
        this.result = result;
    }

    public @NotNull Ingredient getIngredient() {
        return this.ingredient;
    }

    @Override
    public @NotNull NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(getIngredient());
    }

    @Override
    public boolean matches(@NotNull Container container, @NotNull Level level) {
        return this.ingredient.test(container.getItem(0));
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


    public static class Serializer extends AbstractTransmutationRecipeSerializer<BoilingRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "boiling");

        @Override
        protected @NotNull BoilingRecipe readFromJson(ResourceLocation recipeId, JsonObject json, int ticksRequired, int minTemperature, float experienceGained) {
            Ingredient ingredient = Ingredient.fromJson(json.get("ingredient"));
            ItemStack result = CraftingHelper.getItemStack(GsonHelper.getAsJsonObject(json, "result"), true);

            return new BoilingRecipe(recipeId, ticksRequired, ingredient, result, minTemperature, experienceGained);
        }

        @Override
        protected @NotNull BoilingRecipe readFromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer, int ticksRequired, int minTemperature, float experienceGained) {
            Ingredient ingredient = Ingredient.fromNetwork(buffer);
            ItemStack result = buffer.readItem();

            return new BoilingRecipe(recipeId, ticksRequired, ingredient, result, minTemperature, experienceGained);
        }

        @Override
        protected void writeToNetwork(FriendlyByteBuf buffer, BoilingRecipe recipe) {
            recipe.getIngredient().toNetwork(buffer);
            buffer.writeItem(recipe.result);
        }
    }


    public static class Type implements RecipeType<BoilingRecipe> {
        private Type() { }
        public static final Type INSTANCE = new Type();
        public static final String ID = "boiling";
    }
}
