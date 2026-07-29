package com.antonyza.duned.features.campfirepot;

import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.features.transmutation.ModStrands;
import com.antonyza.duned.features.transmutation.SpiceWeavingResolver;
import com.antonyza.duned.features.transmutation.SpiceWeavingStrand;
import com.antonyza.duned.features.transmutation.TransmutationFluid;
import com.antonyza.duned.features.campfirepot.block.entity.CampfirePotBlockEntity;
import com.antonyza.duned.features.spice.item.SpiceMelange;
import com.antonyza.duned.features.transmutation.block.entity.AbstractTransmutationProcessorBlockEntity;
import com.antonyza.duned.features.transmutation.item.SpiceMassItem;
import com.antonyza.duned.features.transmutation.recipe.boiling.BoilingRecipe;
import com.antonyza.duned.features.transmutation.recipe.spicebinding.SpiceBindingRecipe;
import com.antonyza.duned.features.transmutation.recipe.spiceweaving.SpiceWeavingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// handles any recipes on the campfire pot that has to do with transmutation (items)
// like hardcoded fluid transmutations (purifired -> spicy liquids) or item transmutation recipes (on purified water and spicy liquids)
public class CampfirePotRecipeHandler {

    public static void process(Level level, BlockPos pos, CampfirePotBlockEntity be) {
        processItemTransmutations(level, pos, be);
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
        int slotCount = be.getIngredientSlotCount();
        for (int i = 0; i < slotCount; i++) {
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

                // has correct environment? -> start ticking
                if (recipe.matchesEnvironment(be)) {
                    be.setTotalTransmutationTicks(i, recipe.getTicksRequired());

                    boolean recipeDone = be.advanceTransmutation(i);
                    if (recipeDone) {
                        ItemStack result = recipe.assemble(singleSlotContainer, level.registryAccess());

                        // remove item & finish recipe
                        stack.shrink(1);
                        be.setIngredientItem(i, stack);

                        finishRecipe(level, pos, be, result, recipe.getExperienceGained());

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
        // Add all inserted ingredient items in a list
        int slotCount = be.getIngredientSlotCount();
        List<ItemStack> insertedItems = new ArrayList<>();
        for (int i = 0; i < slotCount; i++) {
            ItemStack stack = be.getIngredientItem(i);

            if (!stack.isEmpty()) {
                insertedItems.add(stack);
            } else { // empty slot -> reset
                be.resetTransmutation(i);
            }
        }
        if (insertedItems.isEmpty()) {
            be.resetAllTransmutations();
            return;
        }

        // check if inserted items match a recipe
        SimpleContainer ingredientsContainer = be.getIngredientsContainer();
        Optional<SpiceBindingRecipe> match = level.getRecipeManager().getRecipeFor(SpiceBindingRecipe.Type.INSTANCE, ingredientsContainer, level);

        // MATCHES -> start ticking
        // items must exist in a recipe ++++ have the correct environment
        if (match.isPresent()) {
            SpiceBindingRecipe recipe = match.get();

            // has correct environment? -> start ticking
            if (recipe.matchesEnvironment(be)) {
                be.setAllTotalTransmutationTicks(recipe.getTicksRequired());

                boolean recipeDone = be.advanceAllTransmutations();
                if (recipeDone) {
                    ItemStack result = recipe.assemble(ingredientsContainer, level.registryAccess());

                    // remove items & finish recipe
                    for (int i = 0; i < slotCount; i++) {
                        ItemStack stack = be.getIngredientItem(i);
                        if (!stack.isEmpty()) {
                            stack.shrink(1);
                            be.setIngredientItem(i, stack);
                        }
                    }

                    finishRecipe(level, pos, be, result, recipe.getExperienceGained());

                    be.resetAllTransmutations();
                }
            } else { // recipe exists but not the correct environment -> cooldown all
                be.cooldownAllTransmutations();
            }
        } else { // no recipe for inserted items -> reset all
            be.resetAllTransmutations();
        }
    }


    private static void processEssenceRecipes(Level level, BlockPos pos, CampfirePotBlockEntity be) {
        int slotCount = be.getIngredientSlotCount();
        for (int i = 0; i < slotCount; i++) {
            ItemStack ingredient = be.getIngredientItem(i);
            ItemStack catalyst = be.getCatalystItem();

            if (ingredient.isEmpty()) { // empty -> reset
                be.resetTransmutation(i);
                continue;
            }

            // check if ingredient + catalyst match a recipe
            // cases:
            // 1. spice mass + catalyst (recipe match) -> a new bounded spice mass
            // 2. bound spice mass + no catalyst -> converge spice mass
            // 3. unbound spice mass or any other item + no catalyst -> random from all items

            SimpleContainer container = new SimpleContainer(ingredient, catalyst);
            Optional<SpiceWeavingRecipe> match = level.getRecipeManager().getRecipeFor(SpiceWeavingRecipe.Type.INSTANCE, container, level);
            if (match.isEmpty()) {
                // need empty catalyst if no match for convergence or random
                if (!catalyst.isEmpty()) {
                    be.resetTransmutation(i);
                    continue;
                }
            }

            int ticksRequired;
            float experience = 0.0f;
            boolean matchesEnvironment;
            if (match.isPresent()) {
                // logic 1: SPICE WEAVING RECIPE MATCH (spice mass + catalyst -> new bounded spice mass)
                SpiceWeavingRecipe recipe = match.get();
                ticksRequired = recipe.getTicksRequired();
                if (!SpiceMassItem.hasStrand(ingredient, recipe.getResultStrand())) experience = recipe.getExperienceGained(); // if strand already exists -> no exp
                matchesEnvironment = recipe.matchesEnvironment(be);
            } else {
                // logic 2/3: CONVERGENCE (no catalyst)
                ticksRequired = DunedConfig.SPICE_WEAVING_CONVERGENCE_TICKS.get();
                if (SpiceMassItem.isBounded(ingredient)) experience = 1.0f;
                matchesEnvironment = be.matchesEnvironment(TransmutationFluid.SPICE_ESSENCE, DunedConfig.MINIMUM_SPICE_LIQUIDS_TEMPERATURE.get());
            }

            // TICKING LOGIC
            // has correct environment? -> start ticking
            if (matchesEnvironment) {
                be.setTotalTransmutationTicks(i, ticksRequired);

                boolean recipeDone = be.advanceTransmutation(i);
                if (recipeDone) {
                    ItemStack result;
                    if (match.isPresent()) {
                        // logic 1
                        SpiceWeavingRecipe recipe = match.get();
                        result = recipe.assemble(container, level.registryAccess());

                        // consume catalyst as well
                        if (!catalyst.isEmpty()) {
                            catalyst.shrink(1);
                            be.setCatalystItem(catalyst.isEmpty() ? ItemStack.EMPTY : catalyst);
                        }
                    } else  {
                        // logic 2 & 3
                        result = SpiceWeavingResolver.resolveConvergence(ingredient, level, level.random);
                    }

                    // remove ingredient & finish recipe (handles failed convergence)
                    ingredient.shrink(1);
                    be.setIngredientItem(i, ingredient);

                    finishRecipe(level, pos, be, result, experience);

                    be.resetTransmutation(i);
                }
            } else { // not the correct environment -> reset entire process
                be.resetTransmutation(i);
            }
        }
    }


    private static void finishRecipe(Level level, BlockPos pos, CampfirePotBlockEntity be, ItemStack result, float experience) {
        be.addFluidLevel(-be.getCurrentFluidCost());

        double x = pos.getX() + 0.5;
        double y = pos.getY() + 1.0;
        double z = pos.getZ() + 0.5;
        if (!result.isEmpty()) {
            level.addFreshEntity(new ItemEntity(level, x, y, z, result));
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5F, 1.0F);

            if (level instanceof ServerLevel serverLevel && experience > 0.0f) {
                ExperienceOrb.award(serverLevel, new Vec3(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5), (int) experience);
            }
        } else { // empty result -> failed recipe (convergence)
            level.playSound(null, pos, SoundEvents.SQUID_SQUIRT, SoundSource.BLOCKS, 0.5F, 0.8F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                        ParticleTypes.SQUID_INK,
                        x, y, z,
                        10,
                        0.1, 0.05, 0.1,
                        0.04
                );

                serverLevel.sendParticles(
                        ParticleTypes.LARGE_SMOKE,
                        x, y, z,
                        6,
                        0.15, 0.1, 0.15,
                        0.02
                );
            }
        }
    }
}
