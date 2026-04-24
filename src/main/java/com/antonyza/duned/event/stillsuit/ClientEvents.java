package com.antonyza.duned.event.stillsuit;

import com.antonyza.duned.DunedMod;
import com.antonyza.duned.client.KeyBinding;
import com.antonyza.duned.client.screen.StillsuitDiagnosticButton;
import com.antonyza.duned.client.screen.StillsuitDiagnosticScreen;
import com.antonyza.duned.client.StillsuitTooltipData;
import com.antonyza.duned.config.DunedClientConfig;
import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.effect.ModEffects;
import com.antonyza.duned.item.custom.StillsuitAttachmentItem;
import com.antonyza.duned.item.custom.StillsuitUpgradeItem;
import com.antonyza.duned.stillsuit.StillsuitItem;
import com.antonyza.duned.stillsuit.StillsuitPlayer;
import com.antonyza.duned.util.StillsuitUtils;
import com.mojang.datafixers.util.Either;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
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

            event.addListener(new StillsuitDiagnosticButton(x, y));
        }
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event){
        if (KeyBinding.OPEN_STILLSUIT_DIAGNOSTIC.consumeClick()) {
            Player player = Minecraft.getInstance().player;
            if (player != null && !player.isCreative() && !player.isSpectator() && StillsuitPlayer.of(player).isWearingAnyStillsuitArmor()) {
                Minecraft mc = Minecraft.getInstance();
                mc.setScreen(new StillsuitDiagnosticScreen(mc.screen));
            }
        }
    }


    // for the limping effect
    @SubscribeEvent
    public static void onFovModify(ComputeFovModifierEvent event) {
        Player player = event.getPlayer();

        if (player.hasEffect(ModEffects.LIMPING.get())) {
            // force the FOV modifier back to normal (due to slowness)
            event.setNewFovModifier(1.0F);
        }
    }


    // limping effect bone sound
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event){
        if (event.side.isClient() && event.phase == TickEvent.Phase.END) {
            Player player = event.player;

            if (player != null && player.hasEffect(ModEffects.LIMPING.get())){
                boolean moving = Math.abs(player.xxa) > 0.01F || Math.abs(player.zza) > 0.01F;

                MobEffectInstance effect = player.getEffect(ModEffects.LIMPING.get());
                if (effect != null){
                    int ticksLeft = effect.getDuration();
                    int maxTicks = DunedConfig.STILLSUIT_STILLPADS_MAX_LIMPING.get() * 20;
                    int segment = maxTicks / 3;

                    if (ticksLeft > segment && ticksLeft % 25 == 0 && moving) { // for phases 1 and 2 when walking
                        player.level().playLocalSound(player.getX(), player.getY(), player.getZ(), SoundEvents.SKELETON_STEP, player.getSoundSource(), 0.3F, 0.8F, false);
                    }
                }
            }
        }
    }



    // STILLSUIT ARMOR
    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event){
        List<Component> tooltip = event.getToolTip();
        StillsuitItem stillsuit = StillsuitItem.of(event.getItemStack());

        if (stillsuit.isStillsuit()) {
            tooltip.add(1, Component.literal("➤ ").append(Component.translatable("tooltip.duned.is_stillsuit")).withStyle(Style.EMPTY.withColor(0xa3988d))); // below item name

            List<Component> altLines = new ArrayList<>();

            // STILLSUIT STATS
            int retentionPercentage = stillsuit.getRetentionPercentage();
            int timeReduction = stillsuit.getTimeReduction();
            int bonusQuenchPercentage = stillsuit.getBonusQuenchPercentage();

            altLines.add(Component.empty());
            altLines.add(Component.translatable("tooltip.duned.stillsuit_stats").withStyle(ChatFormatting.GRAY));

            var tier = stillsuit.getUpgradeTier(StillsuitUpgradeItem.Type.RETENTION_PERCENTAGE);
            altLines.add(Component.literal("+" + retentionPercentage + "% ")
                    .append(Component.translatable("tooltip.duned.water_retention"))
                    .withStyle(ChatFormatting.AQUA)
                    .append(getTierFirstLetter(tier)));

            tier = stillsuit.getUpgradeTier(StillsuitUpgradeItem.Type.TIME_REDUCTION);
            altLines.add(Component.literal("-" + timeReduction + "s ")
                    .append(Component.translatable("tooltip.duned.retention_time_reduction"))
                    .withStyle(ChatFormatting.YELLOW)
                    .append(getTierFirstLetter(tier)));

            if (bonusQuenchPercentage > 0) {
                altLines.add(Component.literal("+" + bonusQuenchPercentage + "% ")
                        .append(Component.translatable("tooltip.duned.bonus_quench_percentage"))
                        .withStyle(ChatFormatting.BLUE));
            }

            altLines.add(Component.literal("[WATER_BAR]").withStyle(ChatFormatting.BLACK)); // anchor for water tank render


            // Add above advanced tooltip text
            int insertIndex = tooltip.size();
            if (event.getFlags().isAdvanced()){
                int advancedLines = 1; // id name
                if (stillsuit.stack.isDamaged()) advancedLines++; // durability
                if (stillsuit.stack.hasTag()) advancedLines++; // nbt data

                insertIndex = Math.max(0, tooltip.size() - advancedLines);
            }
            tooltip.addAll(insertIndex, altLines);
        }
    }
    private static Component getTierFirstLetter(StillsuitUpgradeItem.Tier tier){
        if (tier == StillsuitUpgradeItem.Tier.NONE || tier == StillsuitUpgradeItem.Tier.SINGLE) return Component.empty();

        String translatedName = Component.translatable(tier.translationKey).getString();
        String initial = !translatedName.isEmpty() ? translatedName.substring(0, 1).toUpperCase() : "";
        return Component.literal(" (" + initial + ")").withStyle(tier.color);
    }

    @SubscribeEvent
    public static void onGatherTooltipComponents(RenderTooltipEvent.GatherComponents event) {
        StillsuitItem stillsuit = StillsuitItem.of(event.getItemStack());

        if (stillsuit.isStillsuit()) {
            int water = stillsuit.getWaterStored();
            int capacity = stillsuit.getCapacity();

            // tooltip width and find anchor
            Font font = Minecraft.getInstance().font;
            int targetIndex = -1;
            int i = 0;
            for (var element : event.getTooltipElements()){
                if (element.left().isPresent()){
                    String text = element.left().get().getString();
                    if (text.contains("[WATER_BAR]")){
                        targetIndex = i;
                    }
                }
                i++;
            }

            var tier = stillsuit.getUpgradeTier(StillsuitUpgradeItem.Type.WATER_CAPACITY);
            StillsuitTooltipData data = new StillsuitTooltipData(water, capacity, tier.ordinal());
            if (targetIndex != -1) {
                event.getTooltipElements().set(targetIndex, Either.right(data));
            }else{
                event.getTooltipElements().add(Either.right(data)); // fallback
            }
        }
    }
}
