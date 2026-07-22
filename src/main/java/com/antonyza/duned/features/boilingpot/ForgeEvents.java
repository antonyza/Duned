package com.antonyza.duned.features.boilingpot;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.features.boilingpot.BoilingPotFluid;
import com.antonyza.duned.features.boilingpot.block.CampfirePotBlock;
import com.antonyza.duned.registry.ModBlocks;
import com.antonyza.duned.features.boilingpot.block.SpicyCampfireBlock;
import com.antonyza.duned.features.boilingpot.block.entity.CampfirePotBlockEntity;
import com.antonyza.duned.features.boilingpot.block.entity.SpicyCampfireBlockEntity;
import com.antonyza.duned.registry.ModItems;
import com.antonyza.duned.features.spice.item.SpiceMelange;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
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
        InteractionHand hand = event.getHand();

        // vanilla campfire can either become a spicy campfire or a campfire with a pot
        if (state.getBlock() == Blocks.CAMPFIRE) {
            // all check the held stack
            if (CampfireConversion.tryConvertToSpicyCampfire(level, pos, player, stack, state)) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
                return;
            }

            if (CampfireConversion.tryConvertToPot(level, pos, player, stack, state)) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
                return;
            }
        }
    }
}