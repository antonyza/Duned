package com.antonyza.duned.client;

import net.minecraft.world.inventory.tooltip.TooltipComponent;

public record StillsuitTooltipData(int waterStored, int capacity, int tooltipWidth) implements TooltipComponent {
}
