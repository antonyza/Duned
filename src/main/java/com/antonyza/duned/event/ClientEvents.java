package com.antonyza.duned.event;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.client.KeyBinding;
import com.antonyza.duned.client.StillsuitButton;
import com.antonyza.duned.client.StillsuitScreen;
import com.antonyza.duned.config.DunedClientConfig;
import com.antonyza.duned.effect.ModEffects;
import com.antonyza.duned.item.custom.SpiceMelange;
import com.antonyza.duned.item.custom.StillsuitArmorItem;
import com.antonyza.duned.util.GeneralUtils;
import com.antonyza.duned.util.StillsuitUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;


@Mod.EventBusSubscriber(modid = DunedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientEvents{

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event){
        List<Component> tooltip = event.getToolTip();
        ItemStack stack = event.getItemStack();

        // WATER BUCKET/BOTTLE TOOLTIP
        if (stack.getItem() == Items.WATER_BUCKET || (stack.getItem() == Items.POTION && PotionUtils.getPotion(stack) == Potions.WATER)) {
            tooltip.add(Component.empty());

            tooltip.add(Component.literal("\u2139").withStyle(ChatFormatting.BLUE));
            tooltip.add(Component.translatable("tooltip.duned.unsafe_water").withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(Component.translatable("tooltip.duned.unsafe_water2").withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(Component.translatable("tooltip.duned.unsafe_water3").withStyle(ChatFormatting.DARK_GRAY));
        }

        // SPICE MOD NAME
        if (stack.getItem() instanceof SpiceMelange && !SpiceMelange.isOxidized(stack)) {
            Player player = Minecraft.getInstance().player;
            if (player != null && player.isCreative() && SpiceMelange.hasNBT(stack)){
                GeneralUtils.addModNameToTooltip(tooltip, tooltip.size());
            }
        }

    }
}