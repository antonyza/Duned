package com.antonyza.duned.mixin;

import com.antonyza.duned.registry.ModEffects;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EffectRenderingInventoryScreen.class)
public class ModEffectRenderMixin {

    @Inject(method = "getEffectName", at = @At("RETURN"), cancellable = true)
    private void duned_customAmplifierText(MobEffectInstance instance, CallbackInfoReturnable<Component> cir) {
        if (instance.getEffect() == ModEffects.PHOSPHOR.get()) {

            String customLabel = "";
            int amp = instance.getAmplifier();

            if (amp == 0) customLabel = "Mild ";
            else if (amp == 1) customLabel = "Severe ";

            Component originalName = instance.getEffect().getDisplayName();
            Component newDescription = Component.literal(customLabel + originalName.getString());

            cir.setReturnValue(newDescription);
        }
    }
}