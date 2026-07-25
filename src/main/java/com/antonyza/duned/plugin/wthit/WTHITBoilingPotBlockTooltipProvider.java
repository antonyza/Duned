package com.antonyza.duned.plugin.wthit;

import com.antonyza.duned.features.transmutation.TransmutationFluid;
import com.antonyza.duned.features.campfirepot.block.BoilingPotBlock;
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
        TransmutationFluid fluid = state.hasProperty(BoilingPotBlock.FLUID) ? state.getValue(BoilingPotBlock.FLUID) : TransmutationFluid.EMPTY;

        if (waterLevel > 0 && fluid != TransmutationFluid.EMPTY) {
            // Display Fluid Type with its specific color
            MutableComponent fluidComponent = Component.translatable("tooltip.duned.boiling_pot." + fluid.getSerializedName())
                    .withStyle(Style.EMPTY.withColor(fluid.getHexColor()));

            // Display Level (e.g. 2/3)
            MutableComponent levelComponent = Component.literal(" (" + waterLevel + "/" + BoilingPotBlock.CAPACITY + ")")
                    .withStyle(ChatFormatting.GRAY);

            tooltip.addLine(fluidComponent.append(levelComponent));
        } else {
            // Display Empty
            tooltip.addLine(Component.translatable("tooltip.duned.boiling_pot.empty").withStyle(ChatFormatting.GRAY));
        }
    }
}