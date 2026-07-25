package com.antonyza.duned.features.campfirepot;

import com.antonyza.duned.features.transmutation.TransmutationFluid;
import com.antonyza.duned.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

public class BoilingPotInteractionHandler {

    @FunctionalInterface
    public interface WaterUpdater {
        void update(int newLevel, TransmutationFluid newFluid);
    }

    // handles inserting and extracting fluids with bottles
    public static InteractionResult handleWaterInteractions(Level level, BlockPos pos, Player player, InteractionHand hand, int currentLevel, int maxCapacity, TransmutationFluid currentFluid, WaterUpdater updater) {
        ItemStack stack = player.getItemInHand(hand);

        // extract fluid with empty glass bottle
        if (stack.is(Items.GLASS_BOTTLE) && currentLevel > 0) {
            ItemStack filledBottle = ItemStack.EMPTY;
            if (currentFluid == TransmutationFluid.PURIFIED_WATER) filledBottle = new ItemStack(ModItems.PURIFIED_WATER_BOTTLE.get());
            else if (currentFluid == TransmutationFluid.DIRTY_WATER) filledBottle = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER);

            // disallow extracting spicy water for now (until a bottle for it exists)
            if (!filledBottle.isEmpty()) {
                if (!level.isClientSide) {
                    player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, filledBottle));

                    TransmutationFluid nextFluid = (currentLevel - 1 == 0) ? TransmutationFluid.EMPTY : currentFluid;
                    updater.update(currentLevel - 1, nextFluid);

                    level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                    level.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }

        // insert fluid with filled bottle
        TransmutationFluid fluidInHand = TransmutationFluid.EMPTY;
        if (stack.is(ModItems.PURIFIED_WATER_BOTTLE.get())) fluidInHand = TransmutationFluid.PURIFIED_WATER;
        else if (stack.is(Items.POTION) && PotionUtils.getPotion(stack) == Potions.WATER) fluidInHand = TransmutationFluid.DIRTY_WATER;

        if (fluidInHand != TransmutationFluid.EMPTY && currentLevel < maxCapacity) {
            // only insert if empty or if fluids match
            if (currentLevel == 0 || currentFluid == fluidInHand) {
                if (!level.isClientSide) {
                    player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
                    updater.update(currentLevel + 1, fluidInHand);

                    level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                    level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }

        return InteractionResult.PASS;
    }
}