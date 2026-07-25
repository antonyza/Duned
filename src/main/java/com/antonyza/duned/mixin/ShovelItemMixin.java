package com.antonyza.duned.mixin;

import com.antonyza.duned.features.campfirepot.block.SpicyCampfireBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ShovelItem.class)
public class ShovelItemMixin {

    @Redirect(method = "useOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/CampfireBlock;dowse(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V"))
    public void redirectDowse(Entity entity, LevelAccessor level, BlockPos pos, BlockState state){
        if (state.getBlock() instanceof SpicyCampfireBlock){
            SpicyCampfireBlock.dowse(entity, level, pos, state);
        }else{
            CampfireBlock.dowse(entity, level, pos, state);
        }
    }
}
