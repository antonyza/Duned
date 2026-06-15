package com.antonyza.duned.plugin.wthit;

import com.antonyza.duned.features.general.block.CampfirePotBlock;
import com.antonyza.duned.features.general.block.entity.CampfirePotBlockEntity;
import mcp.mobius.waila.api.*;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class WTHITCampfirePotBlockTooltipProvider implements IBlockComponentProvider {

    @Override
    public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config){
        BlockEntity blockEntity = accessor.getBlockEntity();
        if (blockEntity instanceof CampfirePotBlockEntity potBE) {
            BlockState state = blockEntity.getBlockState();

            int burnTime = potBE.getBurnTicks() / 20;
            boolean isSpicy = state.hasProperty(CampfirePotBlock.SPICY_FIRE) && state.getValue(CampfirePotBlock.SPICY_FIRE);
            if (isSpicy && burnTime > 0) {
                tooltip.addLine(Component.literal("Burning: " + burnTime + "s"));
            }

            int boilTime = potBE.getBoilTicks() / 20;
            int totalBoilTime = potBE.getTotalBoilTicks(accessor.getBlockState()) / 20;
            if (potBE.isBoiled(accessor.getBlockState())) {
                tooltip.addLine(Component.literal("Boiling: BOILED"));
            }else if (boilTime > 0 && totalBoilTime > 0) {
                tooltip.addLine(Component.literal("Boiling: " + boilTime + "s/" + totalBoilTime + "s"));
            }
        }
    }

    @Override
    public void appendHead(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
        BlockState state = accessor.getBlockState();

        boolean isSpicy = state.hasProperty(CampfirePotBlock.SPICY_FIRE) && state.getValue(CampfirePotBlock.SPICY_FIRE);
        if (isSpicy){
            Component newTitle = accessor.getBlock().getName().copy().append(Component.literal(" (Spicy)")).withStyle(ChatFormatting.WHITE);
            tooltip.setLine(WailaConstants.OBJECT_NAME_TAG, newTitle);
        }

    }
}
