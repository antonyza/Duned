package com.antonyza.duned.features.campfirepot;

import com.antonyza.duned.DunedMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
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
            if (CampfireConversionHandler.tryConvertToSpicyCampfire(level, pos, player, stack, state)) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
                return;
            }

            if (CampfireConversionHandler.tryConvertToPot(level, pos, player, stack, state)) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
                return;
            }
        }
    }
}