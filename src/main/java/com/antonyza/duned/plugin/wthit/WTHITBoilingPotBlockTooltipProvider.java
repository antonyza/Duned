package com.antonyza.duned.plugin.wthit;

import com.antonyza.duned.features.boilingpot.BoilingPotFluid;
import com.antonyza.duned.features.boilingpot.block.BoilingPotBlock;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.level.block.state.BlockState;

public class WTHITBoilingPotBlockTooltipProvider implements IBlockComponentProvider {

    @Override
    public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config){
        BlockState state = accessor.getBlockState();

        int waterLevel = state.hasProperty(BoilingPotBlock.LEVEL) ? state.getValue(BoilingPotBlock.LEVEL) : 0;
        // Read fluid instead of boolean
        BoilingPotFluid fluid = state.hasProperty(BoilingPotBlock.FLUID) ? state.getValue(BoilingPotBlock.FLUID) : BoilingPotFluid.EMPTY;

        if (waterLevel > 0 && fluid != BoilingPotFluid.EMPTY) {
            // Display Fluid Type with its specific color
            MutableComponent fluidComponent = Component.translatable("tooltip.duned.boiling_pot." + fluid.getSerializedName())
                    .withStyle(Style.EMPTY.withColor(fluid.getHexColor()));

            // Display Level (e.g. 2/3)
            MutableComponent levelComponent = Component.literal("Level: " + waterLevel + "/" + BoilingPotBlock.CAPACITY)
                    .withStyle(ChatFormatting.GRAY);

            tooltip.addLine(fluidComponent);
            tooltip.addLine(levelComponent);
        } else {
            // Display Empty
            tooltip.addLine(Component.translatable("tooltip.duned.boiling_pot.empty").withStyle(ChatFormatting.GRAY));
        }
    }
}