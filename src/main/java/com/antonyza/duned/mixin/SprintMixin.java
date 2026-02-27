package com.antonyza.duned.mixin;

import com.antonyza.duned.capabilities.ModCapabilities;
import com.antonyza.duned.config.DunedConfig;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Disable sprinting if thirst <= STOP_SPRINTING_LEVEL
@Mixin(LocalPlayer.class)
public class SprintMixin {

    @Inject(method = "hasEnoughFoodToStartSprinting", at = @At("HEAD"), cancellable = true)
    public void duned_checkThirstForSprint(CallbackInfoReturnable<Boolean> cir) {
        LocalPlayer player = (LocalPlayer)(Object)this;
        if (player.isCreative() || player.isSpectator()) return;

        var cap = player.getCapability(ModCapabilities.PLAYER_THIRST).resolve();
        if (cap.isPresent()){
            if (cap.get().getThirstLevel() <= DunedConfig.STOP_SPRINTING_LEVEL.get()){
                cir.setReturnValue(false);
            }
        }
    }
}
