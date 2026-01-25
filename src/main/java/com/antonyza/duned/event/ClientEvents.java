package com.antonyza.duned.event;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.client.KeyBinding;
import com.antonyza.duned.client.StillsuitButton;
import com.antonyza.duned.client.StillsuitScreen;
import com.antonyza.duned.config.DunedClientConfig;
import com.antonyza.duned.effect.ModEffects;
import com.antonyza.duned.item.custom.StillsuitArmorItem;
import com.antonyza.duned.util.StillsuitUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;


@Mod.EventBusSubscriber(modid = DunedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientEvents{
    private static final ResourceLocation MILD_PHOSPHOR_SHADER = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "shaders/post/mild_phosphor.json");
    private static final ResourceLocation SEVERE_PHOSPHOR_SHADER = ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "shaders/post/severe_phosphor.json");



    // Apply low thirst shaders
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event){
        if (event.phase == TickEvent.Phase.START){
            Minecraft mc = Minecraft.getInstance();

            if (mc.player == null || mc.level == null) return;


            MobEffectInstance phosphorEffect = mc.player.getEffect(ModEffects.PHOSPHOR.get());
            if (phosphorEffect != null){
                int phosphorAmplifier = phosphorEffect.getAmplifier();
                ResourceLocation targetShader = (phosphorAmplifier >= 1) ? SEVERE_PHOSPHOR_SHADER : MILD_PHOSPHOR_SHADER;
                String targetString = targetShader.toString();

                if (mc.gameRenderer.currentEffect() == null){ // If not loaded, load it
                    mc.gameRenderer.loadEffect(targetShader);
                }else if (!mc.gameRenderer.currentEffect().getName().equals(targetString)){ // If amplifier changed then update it
                    mc.gameRenderer.loadEffect(targetShader);
                }
            }else{
                if (mc.gameRenderer.currentEffect() != null){
                    if (mc.gameRenderer.currentEffect().getName().equals(MILD_PHOSPHOR_SHADER.toString()) || mc.gameRenderer.currentEffect().getName().equals(SEVERE_PHOSPHOR_SHADER.toString())){
                        mc.gameRenderer.shutdownEffect();
                    }
                }
            }
        }
    }



    // Append stillsuit stats at the end of the tooltip by pressing ALT
    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event){
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof StillsuitArmorItem stillsuit)) return;

        // Add alt tooltip
        List<Component> altLines = new ArrayList<>();
        if (Screen.hasAltDown()){
            int retentionPercentage = stillsuit.getRetentionPercentage(stack);
            int timeReduction = stillsuit.getTimeReduction(stack);
            int waterCapacity = stillsuit.getCapacity(stack);

            altLines.add(Component.literal("+" + waterCapacity + "L ")
                    .append(Component.translatable("tooltip.duned.stillsuit_water_capacity"))
                    .withStyle(ChatFormatting.DARK_AQUA));

            altLines.add(Component.literal("+" + retentionPercentage + "% ")
                    .append(Component.translatable("tooltip.duned.water_retention"))
                    .withStyle(ChatFormatting.AQUA));

            altLines.add(Component.literal("-" + timeReduction + "s ")
                    .append(Component.translatable("tooltip.duned.retention_time_reduction"))
                    .withStyle(ChatFormatting.YELLOW));
        }else{
            altLines.add(Component.translatable("tooltip.duned.hold_alt")
                    .withStyle(ChatFormatting.DARK_GRAY).withStyle(ChatFormatting.ITALIC));
        }


        // Add before 'When on'
        int insertIndex = -1;
        String headerKey = "item.modifiers." + stack.getEquipmentSlot();
        List<Component> tooltip = event.getToolTip();
        for (int i = 0; i < tooltip.size(); i++){
            Component line = tooltip.get(i);
            if (line.getContents() instanceof TranslatableContents translatable){
                if (translatable.getKey().equals(headerKey)){
                    insertIndex = i;
                    break;
                }
            }
        }

        if (insertIndex != -1){
            tooltip.addAll(insertIndex, altLines);
        }else{ // Fallback
            tooltip.addAll(altLines);
        }
    }
    private static boolean isComponentBlue(Component component){
        if (component.getStyle().getColor() != null){
            if (component.getStyle().getColor().equals(TextColor.fromLegacyFormat(ChatFormatting.BLUE))) return true;
        }
        for (Component sibling : component.getSiblings()){
            if (sibling.getStyle().getColor() != null){
                if (sibling.getStyle().getColor().equals(TextColor.fromLegacyFormat(ChatFormatting.BLUE))) return true;
            }
        }
        return false;
    }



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
}