package com.antonyza.duned.mixin;

import com.antonyza.duned.features.thirst.ThirstUtils;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Allow drinking items that are normally not edible/drinkable
@Mixin(Item.class)
public class ItemMixin {

    @Inject(method = "getUseDuration", at = @At("HEAD"), cancellable = true)
    private void duned_modifyUseDuration(ItemStack item, CallbackInfoReturnable<Integer> cir) {
        if (!item.isEdible() && ThirstUtils.isDrinkable(item)){
            cir.setReturnValue(32);
        }
    }

    @Inject(method = "getUseAnimation", at = @At("HEAD"), cancellable = true)
    private void duned_modifyUseAnimation(ItemStack item, CallbackInfoReturnable<UseAnim> cir) {
        if (!item.isEdible() && ThirstUtils.isDrinkable(item)){
            cir.setReturnValue(UseAnim.DRINK);
        }
    }
}