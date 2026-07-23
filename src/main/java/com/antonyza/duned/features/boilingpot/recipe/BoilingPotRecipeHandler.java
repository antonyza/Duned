package com.antonyza.duned.features.boilingpot.recipe;

import com.antonyza.duned.features.boilingpot.BoilingPotFluid;
import com.antonyza.duned.features.boilingpot.block.entity.CampfirePotBlockEntity;
import com.antonyza.duned.features.spice.item.SpiceMelange;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

// handles any recipes on the campfire pot that has to do with items
// like fluid transmutations (purifired -> spicy liquids) or item recipes (on purified water and spicy liquids)
public class BoilingPotRecipeHandler {

    public static void process(Level level, BlockPos pos, CampfirePotBlockEntity be) {
        if (tryItemRecipe(level, pos, be)) {
            return;
        }

        if (tryFluidTransmutation(level, pos, be)) {
            return;
        }
    }


    // Purified Water -> Spice Resin or Spice Essence
    public static boolean tryFluidTransmutation(Level level, BlockPos pos, CampfirePotBlockEntity be) {
        if (!be.isReadyForFluidTransmutation()) return false;

        AABB boundingBox = new AABB(pos.getX() + 0.2, pos.getY() + 0.3, pos.getZ() + 0.2, pos.getX() + 0.8, pos.getY() + 0.9, pos.getZ() + 0.8);
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, boundingBox);

        for (ItemEntity itemEntity : items) {
            ItemStack stack = itemEntity.getItem();
            if (SpiceMelange.isOxidized(stack)) {
                consumeItemEntity(itemEntity);
                be.setCurrentFluid(BoilingPotFluid.SPICE_RESIN);
                level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.0F);
                return true;
            } else if (SpiceMelange.isFresh(stack)) {
                consumeItemEntity(itemEntity);
                be.setCurrentFluid(BoilingPotFluid.SPICE_ESSENCE);
                level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 0.5F);
                return true;
            }
        }
        return false;
    }


    // Item Recipes in Purified Water, Spice Resin or Spice Essence
    public static boolean tryItemRecipe(Level level, BlockPos pos, CampfirePotBlockEntity be) {
        if (!be.isReadyForItemRecipes()) return false;

        return false;
    }




    private static void consumeItemEntity(ItemEntity itemEntity) {
        ItemStack stack = itemEntity.getItem();
        if (!stack.isEmpty()) {
            stack.shrink(1);
            if (stack.isEmpty()) itemEntity.discard();
        }
    }
}
