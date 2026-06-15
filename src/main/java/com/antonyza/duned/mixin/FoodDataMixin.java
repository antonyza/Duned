package com.antonyza.duned.mixin;

import com.antonyza.duned.registry.ModCapabilities;
import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.features.thirst.ThirstData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.concurrent.atomic.AtomicBoolean;

// Stops regen if thirst is or is below stopRegenLevel.
@Mixin(FoodData.class)
public class FoodDataMixin {

    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isHurt()Z"))
    public boolean duned_interceptIsHurt(Player player){
        AtomicBoolean shouldStopRegen = new AtomicBoolean(false);
        player.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(thirst -> {
            if (thirst instanceof ThirstData thirstData){
                if (thirstData.getThirstLevel() <= DunedConfig.STOP_REGEN_LEVEL.get()){
                    shouldStopRegen.set(true);
                }
            }
        });

        if (shouldStopRegen.get()){
                return false;
        }
        return player.isHurt(); // Return normal value
    }
}