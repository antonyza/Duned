package com.antonyza.duned.registry;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.transmutation.recipe.spicebinding.SpiceBindingRecipe;
import com.antonyza.duned.features.transmutation.recipe.boiling.BoilingRecipe;
import com.antonyza.duned.features.stillsuit.recipe.StillsuitRemovalRecipe;
import com.antonyza.duned.features.stillsuit.recipe.StillsuitUpgradeRecipe;
import com.antonyza.duned.features.transmutation.recipe.spiceweaving.SpiceWeavingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModRecipes {

    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, DunedMod.MOD_ID);

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, DunedMod.MOD_ID);




    // SERIALIZERS
    public static final RegistryObject<StillsuitUpgradeRecipe.Serializer> STILLSUIT_UPGRADE_SERIALIZER = SERIALIZERS.register("stillsuit_upgrade",
            () -> StillsuitUpgradeRecipe.Serializer.INSTANCE);

    public static final RegistryObject<RecipeSerializer<StillsuitRemovalRecipe>> STILLSUIT_REMOVAL = SERIALIZERS.register("stillsuit_removal",
            () -> new SimpleCraftingRecipeSerializer<>(StillsuitRemovalRecipe::new));


    public static final RegistryObject<BoilingRecipe.Serializer> BOILING_SERIALIZER = SERIALIZERS.register("boiling",
            () -> BoilingRecipe.Serializer.INSTANCE);

    public static final RegistryObject<SpiceBindingRecipe.Serializer> SPICE_BINDING_SERIALIZER = SERIALIZERS.register("spice_binding",
            () -> SpiceBindingRecipe.Serializer.INSTANCE);

    public static final RegistryObject<SpiceWeavingRecipe.Serializer> SPICE_WEAVING_SERIALIZER = SERIALIZERS.register("spice_weaving",
            () -> SpiceWeavingRecipe.Serializer.INSTANCE);



    // RECIPE TYPES
    public static final RegistryObject<BoilingRecipe.Type> BOILING_TYPE =
            RECIPE_TYPES.register("boiling", () -> BoilingRecipe.Type.INSTANCE);

    public static final RegistryObject<SpiceBindingRecipe.Type> SPICE_BINDING_TYPE =
            RECIPE_TYPES.register("spice_binding", () -> SpiceBindingRecipe.Type.INSTANCE);

    public static final RegistryObject<SpiceWeavingRecipe.Type> SPICE_WEAVING_TYPE =
            RECIPE_TYPES.register("spice_weaving", () -> SpiceWeavingRecipe.Type.INSTANCE);



    public static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
        RECIPE_TYPES.register(bus);
    }
}
