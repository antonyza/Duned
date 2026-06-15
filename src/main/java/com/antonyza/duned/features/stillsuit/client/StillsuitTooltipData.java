package com.antonyza.duned.features.stillsuit.client;

import net.minecraft.world.inventory.tooltip.TooltipComponent;

public record StillsuitTooltipData(int waterStored, int capacity, int tierOrdinal) implements TooltipComponent {
}
