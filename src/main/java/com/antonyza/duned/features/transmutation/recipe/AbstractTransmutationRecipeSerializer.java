package com.antonyza.duned.features.transmutation.recipe;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractTransmutationRecipeSerializer<T extends AbstractTransmutationRecipe> implements RecipeSerializer<T> {

    // ---- ABSTRACTS TO BE IMPLEMENTED ----
    protected abstract @NotNull T readFromJson(ResourceLocation recipeId, JsonObject json, int ticksRequired, int minTemperature, float experienceGained);
    protected abstract @NotNull T readFromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer, int ticksRequired, int minTemperature, float experienceGained);
    protected abstract void writeToNetwork(FriendlyByteBuf buffer, T recipe);




    @Override
    public @NotNull T fromJson(@NotNull ResourceLocation recipeId, @NotNull JsonObject json) {
        int ticksRequired = GsonHelper.getAsInt(json, "ticks_required");
        int minTemp = GsonHelper.getAsInt(json, "min_temperature");
        float experience = GsonHelper.getAsFloat(json, "experience", 0.0F);

        return readFromJson(recipeId, json, ticksRequired, minTemp, experience);
    }

    @Override
    public @Nullable T fromNetwork(@NotNull ResourceLocation recipeId, @NotNull FriendlyByteBuf buffer) {
        int ticksRequired = buffer.readInt();
        int minTemp = buffer.readInt();
        float experience = buffer.readFloat();

        return readFromNetwork(recipeId, buffer, ticksRequired, minTemp, experience);
    }

    @Override
    public void toNetwork(@NotNull FriendlyByteBuf buffer, @NotNull T recipe) {
        buffer.writeInt(recipe.getTicksRequired());
        buffer.writeInt(recipe.getMinTemperature());
        buffer.writeFloat(recipe.getExperienceGained());

        writeToNetwork(buffer, recipe);
    }
}
