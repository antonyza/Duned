package com.antonyza.duned.mixin;

import com.antonyza.duned.registry.ModCapabilities;
import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.features.thirst.ThirstData;
import com.antonyza.duned.features.thirst.ThirstUtils;
import net.minecraft.client.Minecraft;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squeek.appleskin.api.event.HUDOverlayEvent;
import squeek.appleskin.client.HUDOverlayHandler;

import java.util.concurrent.atomic.AtomicBoolean;

@Mixin(HUDOverlayHandler.class)
public class AppleskinMixin {

    // Disables estimated health overlay from the consumption of a food item if the player cannot regenerate health due to thirst
    // Counts if consuming that item will restore the regeneration ability
    @Inject(method = "drawHealthOverlay(Lsqueek/appleskin/api/event/HUDOverlayEvent$HealthRestored;Lnet/minecraft/client/Minecraft;F)V", at = @At("HEAD"), cancellable = true, remap = false)
    private static void duned_checkThirstForHealthOverlay(HUDOverlayEvent.HealthRestored event, Minecraft mc, float alpha, CallbackInfo ci){
        Player player = mc.player;
        if (player == null) {
            return;
        }

        AtomicBoolean shouldCancelOverlay = new AtomicBoolean(false);
        player.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(thirst -> {
            if (thirst instanceof ThirstData thirstData){
                ItemStack stack = event.itemStack;

                int thirstLevel = thirstData.getThirstLevel();
                int thirstValue = ThirstUtils.getPlayerThirstValue(player, stack);
                int modifiedThirst = Math.max(0, Math.min(20, thirstLevel + thirstValue));
                if (modifiedThirst <= DunedConfig.STOP_REGEN_LEVEL.get()){
                    shouldCancelOverlay.set(true);
                }
            }
        });

        if (shouldCancelOverlay.get()){
            ci.cancel();
        }
    }
}
