package com.antonyza.duned.plugin.wthit;

import com.antonyza.duned.features.general.block.entity.SpicyCampfireBlockEntity;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;

public class WTHITSpicyCampfireBlockTooltipProvider implements IBlockComponentProvider {

    @Override
    public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config){
        BlockEntity blockEntity = accessor.getBlockEntity();
        if (blockEntity instanceof SpicyCampfireBlockEntity spicyBE){
            int burnTime = spicyBE.getBurnTicks() / 20;
            if (burnTime > 0) {
                tooltip.addLine(Component.literal("Burning: " + burnTime + "s"));
            }
        }
    }
}
