package com.antonyza.duned.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public class DunedClientConfig {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    // THIRST
    public static ForgeConfigSpec.ConfigValue<Integer> THIRST_HUD_X_OFFSET;
    public static ForgeConfigSpec.ConfigValue<Integer> THIRST_HUD_Y_OFFSET;
    public static ForgeConfigSpec.ConfigValue<Integer> STILLSUIT_BUTTON_X_OFFSET;
    public static ForgeConfigSpec.ConfigValue<Integer> STILLSUIT_BUTTON_Y_OFFSET;
    public static ForgeConfigSpec.ConfigValue<Boolean> SHOW_THIRST_VALUES_TOOLTIP;
    public static ForgeConfigSpec.ConfigValue<Boolean> ALWAYS_SHOW_THIRST_VALUES_TOOLTIP;
    public static ForgeConfigSpec.ConfigValue<Boolean> SHOW_SPICE_SAND_PARTICLES;
    public static ForgeConfigSpec.ConfigValue<Boolean> SHOW_SPICE_SAND_PARTICLES_WAXED;


    static {
        // THIRST
        BUILDER.push("Thirst");

        THIRST_HUD_X_OFFSET = BUILDER.comment("Horizontal offset for the thirst bar.").defineInRange("thirstHud_xOffset", 0, -1000, 1000);
        THIRST_HUD_Y_OFFSET = BUILDER.comment("Vertical offset for the thirst bar.").defineInRange("thirstHud_yoffset", 0, -1000, 1000);
        STILLSUIT_BUTTON_X_OFFSET = BUILDER.comment("Horizontal offset for the stillsuit diagnostic inventory button.").defineInRange("stillsuitButton_xOffset", 0, -1000, 1000);
        STILLSUIT_BUTTON_Y_OFFSET = BUILDER.comment("Vertical offset for the stillsuit diagnostic inventory button.").defineInRange("stillsuitButton_yOffset", 0, -1000, 1000);
        SHOW_THIRST_VALUES_TOOLTIP = BUILDER.comment("If true, shows the thirst values of food and drinks in its tooltip while holding SHIFT.").define("showThirstValuesInTooltip", true);
        ALWAYS_SHOW_THIRST_VALUES_TOOLTIP = BUILDER.comment("If true, shows the thirst values of food and drinks in its tooltip automatically (without holding SHIFT).").define("alwaysShowThirstValuesInTooltip", true);

        BUILDER.pop();




        BUILDER.push("Spice");

        SHOW_SPICE_SAND_PARTICLES = BUILDER.comment("If true then particles on unwaxed spice sand will be shown.").define("showSpiceSandParticles", true);
        SHOW_SPICE_SAND_PARTICLES_WAXED = BUILDER.comment("If true then particles on waxed spice sand will be shown.").define("showWaxedSpiceSandParticles", false);

        BUILDER.pop();

        SPEC = BUILDER.build();
    }
}
