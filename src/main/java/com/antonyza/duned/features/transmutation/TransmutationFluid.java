package com.antonyza.duned.features.transmutation;

import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum TransmutationFluid implements StringRepresentable {
    EMPTY("empty", 0xFFFFFF),
    DIRTY_WATER("dirty_water", 0x3F76E4),
    PURIFIED_WATER("purified_water", 0x84E2FF),
    SPICE_RESIN("spice_resin", 0xFA8F74),
    SPICE_ESSENCE("spice_essence", 0xE65EFF);

    private final String name;
    private final int hexColor;

    TransmutationFluid(String name, int color) {
        this.name = name;
        this.hexColor = color;
    }

    public int getHexColor() {
        return this.hexColor;
    }

    @Override
    public @NotNull String getSerializedName() {
        return this.name;
    }
}
