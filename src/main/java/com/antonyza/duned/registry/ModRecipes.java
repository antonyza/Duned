package com.antonyza.duned.registry;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.basin.recipe.BasinRecipe;
import com.antonyza.duned.features.basin.recipe.BasinRecipeSerializer;
import com.antonyza.duned.features.boilingpot.recipe.BoilingPotRecipe;
import com.antonyza.duned.features.boilingpot.recipe.BoilingPotRecipeSerializer;
import com.antonyza.duned.features.stillsuit.recipe.StillsuitRemovalRecipe;
import com.antonyza.duned.features.stillsuit.recipe.StillsuitUpgradeRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModRecipes {

    // SERIALIZERS
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, DunedMod.MOD_ID);

    public static final RegistryObject<StillsuitUpgradeRecipe.Serializer> STILLSUIT_UPGRADE_SERIALIZER = SERIALIZERS.register("stillsuit_upgrade",
            StillsuitUpgradeRecipe.Serializer::new);

    public static final RegistryObject<RecipeSerializer<StillsuitRemovalRecipe>> STILLSUIT_REMOVAL = SERIALIZERS.register("stillsuit_removal",
            () -> new SimpleCraftingRecipeSerializer<>(StillsuitRemovalRecipe::new));

    public static final RegistryObject<RecipeSerializer<BoilingPotRecipe>> BOILING_POT_SERIALIZER = SERIALIZERS.register("boiling_pot",
            () -> BoilingPotRecipeSerializer.INSTANCE);

    public static final RegistryObject<RecipeSerializer<BasinRecipe>> BASIN_SERIALIZER = SERIALIZERS.register("basin",
            BasinRecipeSerializer::new);


    // RECIPE TYPES
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, DunedMod.MOD_ID);

    public static final RegistryObject<RecipeType<BoilingPotRecipe>> BOILING_POT_TYPE =
            RECIPE_TYPES.register("boiling_pot", () -> BoilingPotRecipe.Type.INSTANCE);

    public static final RegistryObject<RecipeType<BasinRecipe>> BASIN_TYPE =
            RECIPE_TYPES.register("basin", () -> new RecipeType<>() {
                @Override
                public String toString() { return "basin"; }
            });


    public static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
        RECIPE_TYPES.register(bus);
    }
}
