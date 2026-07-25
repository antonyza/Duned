package com.antonyza.duned.plugin.wthit;

import com.antonyza.duned.features.campfirepot.block.entity.SpicyCampfireBlockEntity;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntity;

public class WTHITSpicyCampfireBlockTooltipProvider implements IBlockComponentProvider {

    @Override
    public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config){
        BlockEntity blockEntity = accessor.getBlockEntity();
        if (blockEntity instanceof SpicyCampfireBlockEntity spicyBE){
            int totalSeconds = spicyBE.getBurnTicks() / 20;
            if (totalSeconds > 0) {
                int minutes = totalSeconds / 60;
                int seconds = totalSeconds % 60;

                // Format nicely as MM:SS if its over a minute, else just seconds
                String timeStr = (minutes > 0) ? String.format("%d:%02ds", minutes, seconds) : seconds + "s";

                MutableComponent burnComponent = Component.literal("Spicy Fire: ").withStyle(ChatFormatting.GOLD)
                        .append(Component.literal(timeStr).withStyle(ChatFormatting.YELLOW));
                tooltip.addLine(burnComponent);
            }
        }
    }
}
