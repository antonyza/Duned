package com.antonyza.duned.event.boiling_pot;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.block.ModBlocks;
import com.antonyza.duned.util.GeneralUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = DunedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event){
        List<Component> tooltip = event.getToolTip();
        ItemStack stack = event.getItemStack();

        // MOD NAME
        if (stack.getItem() == ModBlocks.BOILING_POT.get().asItem()) {
            Player player = Minecraft.getInstance().player;
            if (player != null && player.isCreative() && stack.hasTag() && stack.getTag() != null && stack.getTag().contains("waterLevel")) {
                GeneralUtils.addModNameToTooltip(tooltip, tooltip.size());
            }
        }

    }
}
