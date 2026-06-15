package com.antonyza.duned.features.basin.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class BasinRecipeSerializer implements RecipeSerializer<BasinRecipe> {

    @Override
    public BasinRecipe fromJson(@NotNull ResourceLocation recipeId, @NotNull JsonObject json) {
        // 1. Catalyst
        String catalystStr = GsonHelper.getAsString(json, "catalyst_block");
        ResourceLocation blockId = parseLocation(catalystStr);
        Block catalystBlock = ForgeRegistries.BLOCKS.getValue(blockId);
        if (catalystBlock == null || !ForgeRegistries.BLOCKS.containsKey(blockId)) {
            throw new JsonSyntaxException("Unknown 'catalyst_block' registered in basin recipe: " + catalystStr);
        }

        // 2. Dynamic Item Inputs (Up to 3 items)
        List<Ingredient> itemInputs = new ArrayList<>();
        List<Integer> itemCounts = new ArrayList<>();
        JsonArray inputsArray = GsonHelper.getAsJsonArray(json, "item_inputs");

        if (inputsArray.isEmpty() || inputsArray.size() > 3) {
            throw new JsonSyntaxException("Basin recipes must contain between 1 and 3 item inputs.");
        }

        for (int i = 0; i < inputsArray.size(); i++) {
            JsonObject obj = inputsArray.get(i).getAsJsonObject();
            if (!obj.has("ingredient")) {
                throw new JsonSyntaxException("Missing 'ingredient' object at 'item_inputs' index " + i);
            }
            itemInputs.add(Ingredient.fromJson(obj.get("ingredient")));
            itemCounts.add(GsonHelper.getAsInt(obj, "count", 1));
        }

        // 3. Fluid Input
        JsonObject fluidInObj = GsonHelper.getAsJsonObject(json, "fluid_input");
        String fluidInStr = GsonHelper.getAsString(fluidInObj, "fluid");
        ResourceLocation fluidInId = parseLocation(fluidInStr);
        Fluid fluidInputRaw = ForgeRegistries.FLUIDS.getValue(fluidInId);

        if (fluidInputRaw == null || fluidInputRaw == Fluids.EMPTY || !ForgeRegistries.FLUIDS.containsKey(fluidInId)) {
            throw new JsonSyntaxException("Unknown input 'fluid' type in basin recipe: " + fluidInStr);
        }
        int fluidInAmount = GsonHelper.getAsInt(fluidInObj, "amount");
        FluidStack fluidInput = new FluidStack(fluidInputRaw, fluidInAmount);

        // 4. Numerical Temperature and Processing Time
        int requiredTemperature = GsonHelper.getAsInt(json, "required_temperature", 0);
        int processingTime = GsonHelper.getAsInt(json, "processing_time", 200);

        // 5. Outputs
        ItemStack itemOutput = ItemStack.EMPTY;
        FluidStack fluidOutput = FluidStack.EMPTY;

        if (json.has("item_output")) {
            itemOutput = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "item_output"));
        } else if (json.has("fluid_output")) {
            JsonObject fluidOutObj = GsonHelper.getAsJsonObject(json, "fluid_output");
            String fluidOutStr = GsonHelper.getAsString(fluidOutObj, "fluid");
            ResourceLocation fluidOutId = parseLocation(fluidOutStr);
            Fluid fluidOutputRaw = ForgeRegistries.FLUIDS.getValue(fluidOutId);

            if (fluidOutputRaw == null || fluidOutputRaw == Fluids.EMPTY || !ForgeRegistries.FLUIDS.containsKey(fluidOutId)) {
                throw new JsonSyntaxException("Unknown output 'fluid' type in basin recipe: " + fluidOutStr);
            }
            int fluidOutAmount = GsonHelper.getAsInt(fluidOutObj, "amount");
            fluidOutput = new FluidStack(fluidOutputRaw, fluidOutAmount);
        } else {
            throw new JsonSyntaxException("Basin recipes require exactly one output parameter: 'item_output' or 'fluid_output'.");
        }

        return new BasinRecipe(recipeId, catalystBlock, itemInputs, itemCounts, fluidInput,
                requiredTemperature, itemOutput, fluidOutput, processingTime);
    }


    @Override
    public @Nullable BasinRecipe fromNetwork(@NotNull ResourceLocation recipeId, @NotNull FriendlyByteBuf buf) {
        // 1. Catalyst Block
        ResourceLocation blockId = buf.readResourceLocation();
        Block catalystBlock = ForgeRegistries.BLOCKS.getValue(blockId);
        if (catalystBlock == null || !ForgeRegistries.BLOCKS.containsKey(blockId)) {
            throw new IllegalStateException("Client/Server mismatch: Recipe received unknown catalyst block " + blockId);
        }

        // 2. Item Array Buffers
        int itemInputSize = buf.readVarInt();
        List<Ingredient> itemInputs = new ArrayList<>(itemInputSize);
        List<Integer> itemCounts = new ArrayList<>(itemInputSize);
        for (int i = 0; i < itemInputSize; i++) {
            itemInputs.add(Ingredient.fromNetwork(buf));
            itemCounts.add(buf.readVarInt());
        }

        // 3. Extract remaining values
        FluidStack fluidInput = buf.readFluidStack();
        int requiredTemperature = buf.readVarInt();
        ItemStack itemOutput = buf.readItem();
        FluidStack fluidOutput = buf.readFluidStack();
        int processingTime = buf.readVarInt();

        return new BasinRecipe(recipeId, catalystBlock, itemInputs, itemCounts, fluidInput,
                requiredTemperature, itemOutput, fluidOutput, processingTime);
    }

    @Override
    public void toNetwork(@NotNull FriendlyByteBuf buf, @NotNull BasinRecipe recipe) {
        ResourceLocation blockKey = ForgeRegistries.BLOCKS.getKey(recipe.getCatalystBlock());
        buf.writeResourceLocation(blockKey != null ? blockKey : ResourceLocation.fromNamespaceAndPath("minecraft", "air"));

        // item input matrices
        buf.writeVarInt(recipe.getItemInputs().size());
        for (int i = 0; i < recipe.getItemInputs().size(); i++) {
            recipe.getItemInputs().get(i).toNetwork(buf);
            buf.writeVarInt(recipe.getItemCounts().get(i));
        }

        // Serialize remaining values
        buf.writeFluidStack(recipe.getFluidInput());
        buf.writeVarInt(recipe.getRequiredTemperature());
        buf.writeItem(recipe.getItemOutput());
        buf.writeFluidStack(recipe.getFluidOutput());
        buf.writeVarInt(recipe.getProcessingTime());
    }



    private @NotNull ResourceLocation parseLocation(@NotNull String locationStr) {
        int colonIndex = locationStr.indexOf(':');
        if (colonIndex >= 0) {
            String namespace = locationStr.substring(0, colonIndex);
            String path = locationStr.substring(colonIndex + 1);
            return ResourceLocation.fromNamespaceAndPath(namespace, path);
        } else {
            return ResourceLocation.fromNamespaceAndPath("minecraft", locationStr);
        }
    }
}
