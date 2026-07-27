package com.antonyza.duned.features.transmutation.recipe.spiceweaving;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.transmutation.ModStrands;
import com.antonyza.duned.features.transmutation.SpiceWeavingStrand;
import com.antonyza.duned.features.transmutation.TransmutationFluid;
import com.antonyza.duned.features.transmutation.item.SpiceMassItem;
import com.antonyza.duned.features.transmutation.recipe.AbstractTransmutationRecipe;
import com.antonyza.duned.features.transmutation.recipe.AbstractTransmutationRecipeSerializer;
import com.antonyza.duned.registry.ModItems;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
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
import org.jetbrains.annotations.NotNull;

import java.util.Objects;


public class SpiceWeavingRecipe extends AbstractTransmutationRecipe {
    public static final Ingredient SPICE_MASS_INGREDIENT = Ingredient.of(ModItems.SPICE_MASS.get());

    private final Ingredient catalyst;
    private final SpiceWeavingStrand resultStrand;

    protected SpiceWeavingRecipe(ResourceLocation id, int ticksRequired, @NotNull Ingredient catalyst, @NotNull SpiceWeavingStrand resultStrand, int minTemperature, float experienceGained) {
        super(id, ticksRequired, TransmutationFluid.SPICE_ESSENCE, minTemperature, experienceGained);
        this.catalyst = Objects.requireNonNull(catalyst, "Catalyst ingredient cannot be null for recipe " + id);
        if (catalyst.isEmpty()) {
            throw new JsonParseException("Spice weaving recipe '" + id.toString() + "' cannot have an empty catalyst!");
        }
        this.resultStrand = Objects.requireNonNull(resultStrand, "Result strand cannot be null for recipe " + id);
    }

    public @NotNull Ingredient getIngredient() {
        return SPICE_MASS_INGREDIENT;
    }

    public @NotNull Ingredient getCatalyst() {
        return this.catalyst;
    }

    public SpiceWeavingStrand getResultStrand() {
        return this.resultStrand;
    }

    public @NotNull NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(SPICE_MASS_INGREDIENT);
        list.add(this.catalyst);
        return list;
    }

    // ingredient first
    // catalyst second
    // all recipes need a catalyst
    @Override
    public boolean matches(@NotNull Container container, @NotNull Level level) {
        if (container.getContainerSize() < 2) return false;

        ItemStack ingredient = container.getItem(0);
        ItemStack catalyst = container.getItem(1);

        // Explicitly reject if the catalyst item stack is empty
        if (catalyst.isEmpty() || this.catalyst.isEmpty()) {
            return false;
        }

        return SPICE_MASS_INGREDIENT.test(ingredient) && this.catalyst.test(catalyst);
    }



    @Override
    public @NotNull ItemStack assemble(@NotNull Container container, @NotNull RegistryAccess registryAccess) {
        ItemStack inputMass = container.getItem(0);
        if (inputMass.isEmpty()) {
            return getResultItem(registryAccess);
        }
        return SpiceMassItem.addStrand(inputMass, this.resultStrand);
    }

    @Override
    public @NotNull ItemStack getResultItem(@NotNull RegistryAccess registryAccess) {
        ItemStack baseMass = new ItemStack(ModItems.SPICE_MASS.get());
        return SpiceMassItem.addStrand(baseMass, this.resultStrand);
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public @NotNull RecipeType<?> getType() {
        return Type.INSTANCE;
    }


    public static class Serializer extends AbstractTransmutationRecipeSerializer<SpiceWeavingRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "spice_weaving");

        @Override
        protected @NotNull SpiceWeavingRecipe readFromJson(ResourceLocation recipeId, JsonObject json, int ticksRequired, int minTemperature, float experienceGained) {
            if (!json.has("catalyst")) {
                throw new JsonParseException("Spice weaving recipe '" + recipeId + "' is missing required 'catalyst' field!");
            }
            Ingredient catalyst = Ingredient.fromJson(json.get("catalyst"));
            if (catalyst.isEmpty()) {
                throw new JsonParseException("Spice weaving recipe '" + recipeId + "' cannot have an empty catalyst!");
            }


            if (!json.has("strand")) {
                throw new JsonParseException("Spice weaving recipe '" + recipeId + "' is missing required 'strand' field!");
            }
            String strandName = GsonHelper.getAsString(json, "strand");
            SpiceWeavingStrand strand = ModStrands.getByName(strandName);
            if (strand == null) {
                throw new JsonParseException("Unknown spice weaving strand: " + strandName);
            }


            return new SpiceWeavingRecipe(recipeId, ticksRequired, catalyst, strand, minTemperature, experienceGained);
        }

        @Override
        protected @NotNull SpiceWeavingRecipe readFromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer, int ticksRequired, int minTemperature, float experienceGained) {
            Ingredient catalyst = Ingredient.fromNetwork(buffer);
            if (catalyst.isEmpty()) {
                throw new IllegalStateException("Received no spice weaving catalyst over network!");
            }

            String strandName = buffer.readUtf();
            SpiceWeavingStrand strand = ModStrands.getByName(strandName);
            if (strand == null) {
                throw new IllegalStateException("Received unknown spice weaving strand over network: " + strandName);
            }

            return new SpiceWeavingRecipe(recipeId, ticksRequired, catalyst, strand, minTemperature, experienceGained);
        }

        @Override
        protected void writeToNetwork(FriendlyByteBuf buffer, SpiceWeavingRecipe recipe) {
            recipe.getCatalyst().toNetwork(buffer);
            buffer.writeUtf(recipe.getResultStrand().getSerializedName());
        }
    }


    public static class Type implements RecipeType<SpiceWeavingRecipe> {
        private Type() { }
        public static final Type INSTANCE = new Type();
        public static final String ID = "spice_weaving";
    }
}
