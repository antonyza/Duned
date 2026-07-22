package com.antonyza.duned.features.boilingpot;

import com.antonyza.duned.features.boilingpot.block.BoilingPotBlock;
import com.antonyza.duned.features.boilingpot.block.CampfirePotBlock;
import com.antonyza.duned.features.boilingpot.block.SpicyCampfireBlock;
import com.antonyza.duned.features.boilingpot.block.entity.CampfirePotBlockEntity;
import com.antonyza.duned.features.boilingpot.block.entity.SpicyCampfireBlockEntity;
import com.antonyza.duned.features.spice.item.SpiceMelange;
import com.antonyza.duned.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;


public class CampfireConversion {

    // Converts or reignites a campfire into a Spicy Campfire using Spice Melange.
    // Works for Vanilla Campfire -> Spicy Campfire, or unlit Spicy Campfire -> lit Spicy Campfire.
    // Returns true if successful, false otherwise.
    public static boolean tryConvertToSpicyCampfire(Level level, BlockPos pos, @Nullable Player player, ItemStack stack, BlockState state) {
        // must hold oxidized spice melange
        if (SpiceMelange.isOxidized(stack)) {
            if (!level.isClientSide) {
                BlockState spicyState;
                if (state.getBlock() == Blocks.CAMPFIRE) { // vanilla -> spicy
                    spicyState = ModBlocks.SPICY_CAMPFIRE.get().defaultBlockState()
                            .setValue(SpicyCampfireBlock.LIT, true)
                            .setValue(SpicyCampfireBlock.WATERLOGGED, state.getValue(CampfireBlock.WATERLOGGED))
                            .setValue(SpicyCampfireBlock.FACING, state.getValue(CampfireBlock.FACING));
                // unlit spicy -> lit spicy
                } else if (state.getBlock() == ModBlocks.SPICY_CAMPFIRE.get() && !state.getValue(SpicyCampfireBlock.LIT) && !state.getValue(SpicyCampfireBlock.WATERLOGGED)) {
                    spicyState = state.setValue(SpicyCampfireBlock.LIT, true);
                // lit stays lit
                } else {
                    return false;
                }

                // no player (aka hopper) || non-creative player -> shrink
                if (player == null || !player.isCreative()) {
                    stack.shrink(1);
                }

                // set the new spicy campfire
                level.setBlock(pos, spicyState, 3);
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof SpicyCampfireBlockEntity spicyBE) {
                    spicyBE.refreshBurnTime();
                }

                level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.75F, 1.0F);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }
            return true;
        }
        return false;
    }

    // Converts a Spicy Campfire back to a Vanilla Campfire using Flint and Steel.
    // Returns true if successful, false otheerwise.
    public static boolean tryConvertToVanillaCampfire(Level level, BlockPos pos, @Nullable Player player, ItemStack stack, BlockState state, InteractionHand hand) {
        if (stack.getItem() == Items.FLINT_AND_STEEL && !state.getValue(SpicyCampfireBlock.WATERLOGGED)) {
            if (!level.isClientSide) {
                BlockState vanillaState = Blocks.CAMPFIRE.defaultBlockState()
                        .setValue(CampfireBlock.LIT, true)
                        .setValue(CampfireBlock.WATERLOGGED, state.getValue(SpicyCampfireBlock.WATERLOGGED))
                        .setValue(CampfireBlock.FACING, state.getValue(SpicyCampfireBlock.FACING));
                level.setBlock(pos, vanillaState, 3);

                // no player (aka hopper) || non-creative player -> damage flint and steel
                if (player != null) {
                    stack.hurtAndBreak(1, player, player1 -> player1.broadcastBreakEvent(hand != null ? hand : InteractionHand.MAIN_HAND));
                } else {
                    stack.hurt(1, level.getRandom(), null);
                    if (stack.getDamageValue() >= stack.getMaxDamage()) {
                        stack.shrink(1);
                    }
                }

                level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }
            return true;
        }
        return false;
    }


    // Converts a Vanilla or Spicy Campfire into a Campfire Pot.
    // Returns true if successful, false otherwise.
    public static boolean tryConvertToPot(Level level, BlockPos pos, Player player, ItemStack stack, BlockState state) {
        // must hold pot
        if (stack.getItem() == ModBlocks.BOILING_POT.get().asItem() && !player.isCrouching()) {
            if (!level.isClientSide) {
                // if spicy retain burn ticks
                boolean isSpicyFire = state.getBlock() == ModBlocks.SPICY_CAMPFIRE.get();
                int burnTicks = isSpicyFire && level.getBlockEntity(pos) instanceof SpicyCampfireBlockEntity spicyBE ? spicyBE.getBurnTicks() : SpicyCampfireBlockEntity.getMaxBurnTicks();

                // set campfire pot block
                BlockState potState = ModBlocks.CAMPFIRE_POT.get().defaultBlockState()
                        .setValue(CampfirePotBlock.FACING, state.getValue(CampfireBlock.FACING))
                        .setValue(CampfirePotBlock.LIT, state.getValue(CampfireBlock.LIT))
                        .setValue(CampfirePotBlock.SPICY_FIRE, isSpicyFire);

                level.setBlock(pos, potState, 3);


                // retain water level + fluid from the held pot
                int waterLevel = 0;
                BoilingPotFluid fluid = BoilingPotFluid.EMPTY;

                if (stack.hasTag() && stack.getTag() != null) {
                    CompoundTag tag = stack.getTag();
                    if (tag.contains("waterLevel")) waterLevel = tag.getInt("waterLevel");
                    if (tag.contains("fluid")) {
                        String fluidStr = tag.getString("fluid");
                        for (BoilingPotFluid f : BoilingPotFluid.values()) {
                            if (f.getSerializedName().equals(fluidStr)) {
                                fluid = f;
                                break;
                            }
                        }
                    }
                }

                if (!player.isCreative()) {
                    stack.shrink(1);
                }

                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof CampfirePotBlockEntity potBE) {
                    potBE.setWaterLevel(waterLevel);
                    potBE.setCurrentFluid(fluid);
                    potBE.setBurnTicks(burnTicks);
                }

                level.playSound(null, pos, SoundEvents.LANTERN_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }
            return true;
        }
        return false;
    }


    public static boolean tryPickupPot(Level level, BlockPos pos, Player player, BlockState state, BlockHitResult hit, InteractionHand hand) {
        double relativeY = hit.getLocation().y - pos.getY();
        if (player.getMainHandItem().isEmpty() && hand == InteractionHand.MAIN_HAND && player.isCrouching() && relativeY >= 0.44){
            if (!level.isClientSide) {
                BlockEntity be = level.getBlockEntity(pos);
                int burnTicks = SpicyCampfireBlockEntity.getMaxBurnTicks();
                if (be instanceof CampfirePotBlockEntity potBE){
                    burnTicks = potBE.getBurnTicks();
                }

                // get fluid properties from blockstate and give the pot item with that fluid
                int currentLevel = state.getValue(CampfirePotBlock.LEVEL);
                BoilingPotFluid fluid = state.getValue(CampfirePotBlock.FLUID);
                ItemStack pot = BoilingPotBlock.getPotItemStack(currentLevel, fluid);
                player.setItemInHand(hand, pot);

                // replace campfire pot with the respective campfire block
                boolean isSpicy = state.getValue(CampfirePotBlock.SPICY_FIRE);
                Block campfireBlock = isSpicy ? ModBlocks.SPICY_CAMPFIRE.get() : Blocks.CAMPFIRE;
                BlockState newState = campfireBlock.defaultBlockState()
                        .setValue(CampfireBlock.LIT, state.getValue(CampfirePotBlock.LIT))
                        .setValue(CampfireBlock.FACING, state.getValue(CampfirePotBlock.FACING));
                level.setBlock(pos, newState, 3);

                be = level.getBlockEntity(pos);
                if (be instanceof SpicyCampfireBlockEntity spicyBE){
                    spicyBE.setBurnTicks(burnTicks); // ensure burn ticks remain the same
                }

                level.playSound(null, pos, SoundEvents.LANTERN_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }

            return true;
        }
        return false;
    }


    // Turn Campfire Pot to Spicy Fire
    public static boolean tryTogglePotSpicy(Level level, BlockPos pos, @Nullable Player player, ItemStack stack, BlockState state) {
        if (SpiceMelange.isOxidized(stack) && (!state.getValue(CampfirePotBlock.LIT) || !state.getValue(CampfirePotBlock.SPICY_FIRE))) {
            if (!level.isClientSide) {
                BlockState newState = state.setValue(CampfirePotBlock.SPICY_FIRE, true)
                        .setValue(CampfirePotBlock.LIT, true)
                        .setValue(CampfirePotBlock.FACING, state.getValue(CampfirePotBlock.FACING));
                level.setBlock(pos, newState, 3);

                // no player (aka hopper) || non-creative player -> shrink
                if (player == null || !player.isCreative()) {
                    stack.shrink(1);
                }

                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof CampfirePotBlockEntity potBE){
                    potBE.refreshBurnTime();
                }

                level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }
            return true;
        }
        return false;
    }

    // Turn Campfire Pot back to Vanilla Fire (Flint and Steel)
    public static boolean tryTogglePotVanilla(Level level, BlockPos pos, @Nullable Player player, ItemStack stack, BlockState state, InteractionHand hand) {
        if (stack.getItem() == Items.FLINT_AND_STEEL && (!state.getValue(CampfirePotBlock.LIT) || state.getValue(CampfirePotBlock.SPICY_FIRE))) {
            if (!level.isClientSide) {
                BlockState newState = state.setValue(CampfirePotBlock.SPICY_FIRE, false)
                        .setValue(CampfirePotBlock.LIT, true)
                        .setValue(CampfirePotBlock.FACING, state.getValue(CampfirePotBlock.FACING));
                level.setBlock(pos, newState, 3);

                // no player (aka hopper) || non-creative player -> damage flint and steel
                if (player != null) {
                    stack.hurtAndBreak(1, player, player1 -> player1.broadcastBreakEvent(hand != null ? hand : InteractionHand.MAIN_HAND));
                } else {
                    stack.hurt(1, level.getRandom(), null);
                    if (stack.getDamageValue() >= stack.getMaxDamage()) {
                        stack.shrink(1);
                    }
                }

                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof CampfirePotBlockEntity potBE){
                    potBE.refreshBurnTime();
                }

                level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }
            return true;
        }
        return false;
    }
}
