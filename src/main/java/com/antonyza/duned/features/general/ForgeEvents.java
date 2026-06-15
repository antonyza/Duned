package com.antonyza.duned.features.general;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.general.block.CampfirePotBlock;
import com.antonyza.duned.registry.ModBlocks;
import com.antonyza.duned.features.general.block.SpicyCampfireBlock;
import com.antonyza.duned.features.general.block.entity.CampfirePotBlockEntity;
import com.antonyza.duned.features.general.block.entity.SpicyCampfireBlockEntity;
import com.antonyza.duned.registry.ModItems;
import com.antonyza.duned.features.spice.item.SpiceMelange;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DunedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeEvents {


    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickBlock event){
        // SPICY CAMPFIRE (FROM VANILLA)
        ItemStack stack = event.getItemStack();
        BlockPos pos = event.getPos();
        Level level = event.getLevel();
        BlockState state = level.getBlockState(pos);
        Player player = event.getEntity();

        if (stack.getItem() == ModItems.SPICE_MELANGE_FRESH.get() && !SpiceMelange.isOxidized(stack) && state.getBlock() == Blocks.CAMPFIRE) {
            if (!level.isClientSide) {
                BlockState spicyState = ModBlocks.SPICY_CAMPFIRE.get().defaultBlockState()
                        .setValue(SpicyCampfireBlock.LIT, true)
                        .setValue(SpicyCampfireBlock.WATERLOGGED, state.getValue(CampfireBlock.WATERLOGGED))
                        .setValue(SpicyCampfireBlock.FACING, state.getValue(CampfireBlock.FACING));
                level.setBlock(pos, spicyState, 3);
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof SpicyCampfireBlockEntity spicyBE){
                    spicyBE.refreshBurnTime();
                }
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);

                if (!player.isCreative()) {
                    stack.shrink(1);
                }

                level.playSound((Player) null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.75F, 1.0F);
            }

            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }

        // CAMPFIRE WITH POT (FROM VANILLA)
        if (stack.getItem() == ModBlocks.BOILING_POT.get().asItem() && state.getBlock() == Blocks.CAMPFIRE && !player.isCrouching()) {
            if (!level.isClientSide) {
                BlockState potState = ModBlocks.CAMPFIRE_POT.get().defaultBlockState()
                        .setValue(CampfirePotBlock.LIT, state.getValue(CampfireBlock.LIT))
                        .setValue(CampfirePotBlock.FACING, state.getValue(CampfireBlock.FACING))
                        .setValue(CampfirePotBlock.SPICY_FIRE, false);
                level.setBlock(pos, potState, 3);
                level.playSound((Player) null, pos, SoundEvents.LANTERN_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);

                // Transfer nbt to block entity
                int waterLevel = 0;
                boolean boiled = false;
                if (stack.hasTag() && stack.getTag() != null){
                    CompoundTag tag = stack.getTag();
                    if (tag.contains("waterLevel")) waterLevel = tag.getInt("waterLevel");
                    if (tag.contains("boiled")) boiled = tag.getBoolean("boiled");
                }
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof CampfirePotBlockEntity potBE){
                    potBE.setWaterLevel(waterLevel);
                    potBE.setBoiledStatus(potState, boiled);
                }

                if (!player.isCreative()) {
                    stack.shrink(1);
                }

                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }

            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }
}
