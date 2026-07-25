package com.antonyza.duned.features.stillsuit.recipe;

import com.antonyza.duned.registry.ModRecipes;
import com.antonyza.duned.features.stillsuit.StillsuitItem;
import com.antonyza.duned.features.stillsuit.StillsuitUtils;
import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class StillsuitUpgradeRecipe extends SmithingTransformRecipe {

    private final Ingredient template;
    private final Ingredient base;
    private final Ingredient addition;
    private final ItemStack result;

    public StillsuitUpgradeRecipe(ResourceLocation id, Ingredient template, Ingredient base, Ingredient addition, ItemStack result) {
        super(id, template, base, addition, result);
        this.template = template;
        this.base = base;
        this.addition = addition;
        this.result = result;
    }

    @Override
    public boolean matches(@NotNull Container container, @NotNull Level level){
        if (!super.matches(container, level)){
            return false;
        }

        // Block an already stillsuit armor or one that cant become a stillsuit
        ItemStack base = container.getItem(1);
        return StillsuitItem.canBecomeStillsuit(base) && !StillsuitItem.isStillsuit(base);
    }

    @Override
    public @NotNull ItemStack assemble(Container container, @NotNull RegistryAccess registryAccess){
        ItemStack baseArmor = container.getItem(1).copy();
        if (!StillsuitItem.canBecomeStillsuit(baseArmor) || StillsuitItem.isStillsuit(baseArmor)){
            return baseArmor;
        }

        int retentionPercentage;
        int capacity;
        int timeReduction;
        double nerfFactor;
        if (baseArmor.getItem() instanceof ArmorItem armorItem){
            nerfFactor = StillsuitUtils.getNerfFactor(armorItem.getMaterial().getName());
        }else{
            String itemName = Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(baseArmor.getItem())).toString();
            nerfFactor = StillsuitUtils.getNerfFactor(itemName);
        }

        EquipmentSlot slot = LivingEntity.getEquipmentSlotForItem(baseArmor);
        retentionPercentage = (int) ((double)StillsuitUtils.getDefaultPercentage(slot) * nerfFactor);
        capacity = (int) ((double)StillsuitUtils.getDefaultCapacity(slot) * nerfFactor);
        timeReduction = (int) ((double)StillsuitUtils.getDefaultTimeReduction(slot) * nerfFactor);

        StillsuitItem.tryMake(baseArmor)
                .withRetentionPercentage(retentionPercentage)
                .withCapacity(capacity)
                .withTimeReduction(timeReduction);
        return baseArmor;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    public static class Serializer implements RecipeSerializer<StillsuitUpgradeRecipe> {
        public static final Serializer INSTANCE = new Serializer();

       @Override
        public @NotNull StillsuitUpgradeRecipe fromJson(@NotNull ResourceLocation recipeID, @NotNull JsonObject json) {
            Ingredient template = Ingredient.fromJson(GsonHelper.getNonNull(json, "template"));
            Ingredient base = Ingredient.fromJson(GsonHelper.getNonNull(json, "base"));
            Ingredient addition = Ingredient.fromJson(GsonHelper.getNonNull(json, "addition"));
            ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
            return new StillsuitUpgradeRecipe(recipeID, template, base, addition, result);
        }

        @Override
        public StillsuitUpgradeRecipe fromNetwork(@NotNull ResourceLocation recipeID, @NotNull FriendlyByteBuf buffer) {
            Ingredient template = Ingredient.fromNetwork(buffer);
            Ingredient base = Ingredient.fromNetwork(buffer);
            Ingredient addition = Ingredient.fromNetwork(buffer);
            ItemStack result = buffer.readItem();
            return new StillsuitUpgradeRecipe(recipeID, template, base, addition, result);
        }

        @Override
        public void toNetwork(@NotNull FriendlyByteBuf buffer, StillsuitUpgradeRecipe recipe) {
            recipe.template.toNetwork(buffer);
            recipe.base.toNetwork(buffer);
            recipe.addition.toNetwork(buffer);
            buffer.writeItem(recipe.result);
        }
    }
}
