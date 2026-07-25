package com.antonyza.duned.plugin.wthit;

import com.antonyza.duned.config.DunedConfig;
import com.antonyza.duned.features.transmutation.TransmutationFluid;
import com.antonyza.duned.features.campfirepot.block.BoilingPotBlock;
import com.antonyza.duned.features.campfirepot.block.CampfirePotBlock;
import com.antonyza.duned.features.campfirepot.block.entity.CampfirePotBlockEntity;
import mcp.mobius.waila.api.*;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class WTHITCampfirePotBlockTooltipProvider implements IBlockComponentProvider {

    @Override
    public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config){
        BlockEntity blockEntity = accessor.getBlockEntity();
        if (blockEntity instanceof CampfirePotBlockEntity potBE) {
            BlockState state = blockEntity.getBlockState();

            // Fluid & Level Info
            int waterLevel = potBE.getFluidLevel();
            TransmutationFluid fluid = potBE.getCurrentFluid();
            if (waterLevel > 0 && fluid != TransmutationFluid.EMPTY) {
                MutableComponent fluidComponent = Component.translatable("tooltip.duned.boiling_pot." + fluid.getSerializedName())
                        .withStyle(Style.EMPTY.withColor(fluid.getHexColor()));

                MutableComponent levelComponent = Component.literal(" (" + waterLevel + "/" + BoilingPotBlock.CAPACITY + ")")
                        .withStyle(ChatFormatting.GRAY);

                tooltip.addLine(fluidComponent.append(levelComponent));
            } else {
                tooltip.addLine(Component.translatable("tooltip.duned.boiling_pot.empty").withStyle(ChatFormatting.GRAY));
            }

            // Temperature Info
            int currentTemp = potBE.getIntTemperature();
            String tempStr = currentTemp + "°C";

            ChatFormatting tempColor = (currentTemp >= DunedConfig.MINIMUM_SPICE_LIQUIDS_TEMPERATURE.get()) ? ChatFormatting.GOLD
                    : (currentTemp >= DunedConfig.MINIMUM_PURIFIED_WATER_TEMPERATURE.get())  ? ChatFormatting.YELLOW
                      : ChatFormatting.GRAY;

            MutableComponent tempComponent = Component.literal("Temperature: ").withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(tempStr).withStyle(tempColor));

            tooltip.addLine(tempComponent);

            // Burning Info
            boolean isLit = state.hasProperty(CampfirePotBlock.LIT) && state.getValue(CampfirePotBlock.LIT);
            boolean isSpicy = state.hasProperty(CampfirePotBlock.SPICY_FIRE) && state.getValue(CampfirePotBlock.SPICY_FIRE);
            if (isLit && isSpicy) {
                int totalSeconds = potBE.getBurnTicks() / 20;
                int minutes = totalSeconds / 60;
                int seconds = totalSeconds % 60;

                // Format nicely as MM:SS if it's over a minute, else just seconds
                String timeStr = (minutes > 0) ? String.format("%d:%02ds", minutes, seconds) : seconds + "s";

                MutableComponent burnComponent = Component.literal("Spicy Fire: ").withStyle(ChatFormatting.GOLD)
                        .append(Component.literal(timeStr).withStyle(ChatFormatting.YELLOW));
                tooltip.addLine(burnComponent);
            }

            // Process Boiling Info
            if (potBE.isBoiling()) {
                tooltip.addLine();
                int boilTime = potBE.getBoilingTicks() / 20;
                int totalBoilTime = potBE.getMaxBoilingTicks() / 20;
                double speedup = potBE.getBoilingSpeedup();

                // Create the base string "Boiling: 10s / 30s"
                MutableComponent line = Component.literal("Boiling: " + boilTime + "s / " + totalBoilTime + "s");

                // If speedup is greater than 1.0, append the speedup to the end
                if (speedup > 1.0) {
                    // Format the double to remove .0 if it's a whole number
                    String formattedSpeed = (speedup == Math.floor(speedup)) ? String.format("%.0f", speedup) : String.valueOf(speedup);

                    line.append(Component.literal(" (" + formattedSpeed + "x)").withStyle(ChatFormatting.YELLOW));
                }

                tooltip.addLine(line);
            }

            if (potBE.hasIngredients()) {
                tooltip.addLine(); // empty line to seperate ingredients with above tooltip info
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
