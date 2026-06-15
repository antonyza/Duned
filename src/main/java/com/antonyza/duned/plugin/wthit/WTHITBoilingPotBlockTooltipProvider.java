package com.antonyza.duned.plugin.wthit;

import com.antonyza.duned.features.general.block.BoilingPotBlock;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.state.BlockState;

public class WTHITBoilingPotBlockTooltipProvider implements IBlockComponentProvider {

    @Override
    public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config){
        BlockState state =  accessor.getBlockState();

        int waterLevel = state.hasProperty(BoilingPotBlock.LEVEL) ? state.getValue(BoilingPotBlock.LEVEL) : 0;
        boolean isBoiled = state.hasProperty(BoilingPotBlock.BOILED) && state.getValue(BoilingPotBlock.BOILED);

        MutableComponent component = Component.empty();
        if (waterLevel > 0) {
            component.append("Full");
            if (isBoiled){
                component.append(" (Boiled)");
            }else{
                component.append(" (Unboiled)");
            }
        }else{
            component.append("Empty");
        }

        tooltip.addLine(component);
    }

}
