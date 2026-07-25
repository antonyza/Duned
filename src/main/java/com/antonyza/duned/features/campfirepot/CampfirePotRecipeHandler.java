package com.antonyza.duned.features.campfirepot;

import com.antonyza.duned.features.transmutation.TransmutationFluid;
import com.antonyza.duned.features.campfirepot.block.entity.CampfirePotBlockEntity;
import com.antonyza.duned.features.spice.item.SpiceMelange;
import com.antonyza.duned.features.transmutation.recipe.BoilingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.Optional;

// handles any recipes on the campfire pot that has to do with transmutation (items)
// like hardcoded fluid transmutations (purifired -> spicy liquids) or item transmutation recipes (on purified water and spicy liquids)
public class CampfirePotRecipeHandler {

    public static void process(Level level, BlockPos pos, CampfirePotBlockEntity be) {
        processFluidTransmutation(level, pos, be);
        processItemTransmutations(level, pos, be);
    }


    // Purified Water -> Spice Resin or Spice Essence
    private static void processFluidTransmutation(Level level, BlockPos pos, CampfirePotBlockEntity be) {
        if (!be.isReadyForFluidTransmutation()) return; // must be purified water + have correct temp

        AABB boundingBox = new AABB(pos.getX() + 0.2, pos.getY() + 0.3, pos.getZ() + 0.2, pos.getX() + 0.8, pos.getY() + 0.9, pos.getZ() + 0.8);
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, boundingBox);

        for (ItemEntity itemEntity : items) {
            ItemStack stack = itemEntity.getItem();
            if (SpiceMelange.isOxidized(stack)) {
                consumeItemEntity(itemEntity);
                be.setCurrentFluid(TransmutationFluid.SPICE_RESIN);
                level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.0F);
                return;
            } else if (SpiceMelange.isFresh(stack)) {
                consumeItemEntity(itemEntity);
                be.setCurrentFluid(TransmutationFluid.SPICE_ESSENCE);
                level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 0.5F);
                return;
            }
        }
    }


    // Item Recipes in Purified Water, Spice Resin or Spice Essence
    private static void processItemTransmutations(Level level, BlockPos pos, CampfirePotBlockEntity be) {
        // GLOBAL COOLDOWN LOGIC
        if (!be.isReadyForItemRecipes()) {
            be.cooldownAllTransmutations();
            return;
        };

        TransmutationFluid fluid = be.getCurrentFluid();
        if (fluid == TransmutationFluid.PURIFIED_WATER) {
            processPurifiedRecipes(level, pos, be);
        } else if (fluid == TransmutationFluid.SPICE_RESIN) {
            processResinRecipes(level, pos, be);
        } else if (fluid == TransmutationFluid.SPICE_ESSENCE) {
            processEssenceRecipes(level, pos, be);
        }
    }


    // Purified Water -> 1:1 recipes per slot
    private static void processPurifiedRecipes(Level level, BlockPos pos, CampfirePotBlockEntity be) {
        int ingredientCount = be.getIngredientSlotCount();
        for (int i = 0; i < ingredientCount; i++) {
            ItemStack stack = be.getIngredientItem(i);

            if (stack.isEmpty()) { // empty -> reset
                be.resetTransmutation(i);
                continue;
            }

            // check if item matches a recipe
            SimpleContainer singleSlotContainer = new SimpleContainer(stack);
            Optional<BoilingRecipe> match = level.getRecipeManager().getRecipeFor(BoilingRecipe.Type.INSTANCE, singleSlotContainer, level);

            // MATCHES -> start ticking
            // item must exist in a recipe ++++ have the correct environment
            if (match.isPresent()) {
                BoilingRecipe recipe = match.get();

                // has correct environment?
                if (recipe.matchesEnvironment(be)) {
                    be.setTotalTransmutationTicks(i, recipe.getTicksRequired());

                    boolean recipeDone = be.advanceTransmutation(i);
                    if (recipeDone) {
                        ItemStack result = recipe.assemble(singleSlotContainer, level.registryAccess());

                        // remove item & fluid (depending on cost)
                        stack.shrink(1);
                        be.setIngredientItem(i, stack);
                        be.addFluidLevel(-be.getFluidCost(TransmutationFluid.PURIFIED_WATER));

                        level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, result));
                        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5F, 1.0F);

                        be.resetTransmutation(i);
                    }
                } else { // recipe exists but not the correct environment -> cooldown
                    be.cooldownTransmutation(i);
                }
            } else { // no recipe for this item -> reset
                be.resetTransmutation(i);
            }
        }
    }


    private static void processResinRecipes(Level level, BlockPos pos, CampfirePotBlockEntity be) {

    }


    private static void processEssenceRecipes(Level level, BlockPos pos, CampfirePotBlockEntity be) {

    }






    private static void consumeItemEntity(ItemEntity itemEntity) {
        ItemStack stack = itemEntity.getItem();
        if (!stack.isEmpty()) {
            stack.shrink(1);
            if (stack.isEmpty()) itemEntity.discard();
        }
    }
}
