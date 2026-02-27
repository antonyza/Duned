package com.antonyza.duned.event.stillsuit;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.client.KeyBinding;
import com.antonyza.duned.client.StillsuitButton;
import com.antonyza.duned.client.StillsuitScreen;
import com.antonyza.duned.config.DunedClientConfig;
import com.antonyza.duned.item.custom.SpiceMelange;
import com.antonyza.duned.util.GeneralUtils;
import com.antonyza.duned.util.StillsuitUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = DunedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientEvents {

    // STILLSUIT SCREEN
    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event){
        if (event.getScreen() instanceof InventoryScreen inventoryScreen){
            int x = inventoryScreen.getGuiLeft() + 28 + DunedClientConfig.STILLSUIT_BUTTON_X_OFFSET.get();
            int y = inventoryScreen.getGuiTop() + 66 + DunedClientConfig.STILLSUIT_BUTTON_Y_OFFSET.get();

            event.addListener(new StillsuitButton(x, y));
        }
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event){
        if (KeyBinding.OPEN_STILLSUIT_DIAGNOSTIC.consumeClick()) {
            Player player = Minecraft.getInstance().player;
            if (player != null && !player.isCreative() && !player.isSpectator() && StillsuitUtils.isWearingAnyStillsuitArmor(Minecraft.getInstance().player)) {
                Minecraft mc = Minecraft.getInstance();
                mc.setScreen(new StillsuitScreen(mc.screen));
            }
        }
    }




    // STILLSUIT ARMOR
    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event){
        List<Component> tooltip = event.getToolTip();

        // ALT TOOLTIP
        ItemStack stack = event.getItemStack();
        if (StillsuitUtils.isStillsuit(stack)) {
            List<Component> altLines = new ArrayList<>();
            if (Screen.hasAltDown()) {
                int retentionPercentage = StillsuitUtils.getRetentionPercentage(stack);
                int timeReduction = StillsuitUtils.getTimeReduction(stack);
                int waterCapacity = StillsuitUtils.getCapacity(stack);

                altLines.add(Component.literal("+" + waterCapacity + "L ")
                        .append(Component.translatable("tooltip.duned.stillsuit_water_capacity"))
                        .withStyle(ChatFormatting.DARK_AQUA));

                altLines.add(Component.literal("+" + retentionPercentage + "% ")
                        .append(Component.translatable("tooltip.duned.water_retention"))
                        .withStyle(ChatFormatting.AQUA));

                altLines.add(Component.literal("-" + timeReduction + "s ")
                        .append(Component.translatable("tooltip.duned.retention_time_reduction"))
                        .withStyle(ChatFormatting.YELLOW));
            } else {
                altLines.add(Component.translatable("tooltip.duned.hold_alt")
                        .withStyle(ChatFormatting.DARK_GRAY).withStyle(ChatFormatting.ITALIC));
            }
            tooltip.addAll(altLines);
        }
    }
}
