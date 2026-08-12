package com.antonyza.duned.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public class DunedConfig {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    // --- THIRST ---
    public static ForgeConfigSpec.ConfigValue<Integer> STOP_REGEN_LEVEL;
    public static ForgeConfigSpec.ConfigValue<Integer> STOP_SPRINTING_LEVEL;
    public static ForgeConfigSpec.ConfigValue<Double> MAX_EXHAUSTION;
    public static ForgeConfigSpec.ConfigValue<Integer> SPAWN_GRACE_PERIOD_TICKS;
    public static ForgeConfigSpec.ConfigValue<Integer> RESPAWN_GRACE_PERIOD_TICKS;
    public static ForgeConfigSpec.ConfigValue<Integer> SWEAT_EVAPORATION_TIME;
    public static ForgeConfigSpec.ConfigValue<Boolean> DIZZINESS_WHEN_THIRSTY;

    // --- STILLSUIT ---
    public static ForgeConfigSpec.ConfigValue<Integer> SWEAT_PROCESS_TIME;
    public static ForgeConfigSpec.ConfigValue<Integer> STILLSUIT_DRINK_TIME;
    public static ForgeConfigSpec.ConfigValue<List<? extends Integer>> STILLSUIT_RETENTION_PERCENTAGE;
    public static ForgeConfigSpec.ConfigValue<List<? extends Integer>> STILLSUIT_RETENTION_TIME;
    public static ForgeConfigSpec.ConfigValue<List<? extends Integer>> STILLSUIT_WATER_CAPACITY;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> UPGRADED_VANILLA_STILLSUITS_NERF;

    public static ForgeConfigSpec.ConfigValue<Integer> STILLSUIT_UPGRADES_TIME;
    public static ForgeConfigSpec.ConfigValue<List<? extends Integer>> STILLSUIT_RETENTION_PERCENTAGE_UPGRADES;
    public static ForgeConfigSpec.ConfigValue<List<? extends Integer>> STILLSUIT_RETENTION_TIME_UPGRADES;
    public static ForgeConfigSpec.ConfigValue<List<? extends Integer>> STILLSUIT_WATER_CAPACITY_UPGRADES;
    public static ForgeConfigSpec.ConfigValue<Integer> STILLSUIT_BONUS_QUENCH_PERCENTAGE_UPGRADE;

    public static ForgeConfigSpec.ConfigValue<Integer> STILLSUIT_ATTACHMENTS_TIME;
    public static ForgeConfigSpec.ConfigValue<Integer> STILLSUIT_HEAT_SINK_WATER;
    public static ForgeConfigSpec.ConfigValue<Double> STILLSUIT_STILLAID_CHANCE;
    public static ForgeConfigSpec.ConfigValue<Integer> STILLSUIT_STILLAID_WATER;
    public static ForgeConfigSpec.ConfigValue<Integer> STILLSUIT_STILLPADS_MAX_LIMPING;
    public static ForgeConfigSpec.ConfigValue<Double> STILLSUIT_CRAMPONS_CLIMBING_SPEED;
    public static ForgeConfigSpec.ConfigValue<Double> STILLSUIT_KINETIC_SOLES_BOOST;

    // --- TRANSMUTATION ---
    public static ForgeConfigSpec.ConfigValue<Integer> POT_BOIL_TIME;
    public static ForgeConfigSpec.ConfigValue<Double> SPICY_POT_SPEEDUP;
    public static ForgeConfigSpec.ConfigValue<Integer> MINIMUM_PURIFIED_WATER_TEMPERATURE;
    public static ForgeConfigSpec.ConfigValue<Integer> MINIMUM_SPICE_LIQUIDS_TEMPERATURE;
    public static ForgeConfigSpec.ConfigValue<Integer> SPICE_WEAVING_CONVERGENCE_TICKS;
    public static ForgeConfigSpec.ConfigValue<Boolean> INIT_BOILING_WITH_CAMPFIRE_RECIPES;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> CAMPFIRE_POT_BLACKLISTED_ITEMS;

    // --- SPICE ---
    public static ForgeConfigSpec.ConfigValue<Integer> SPICY_CAMPFIRE_BURN_TIME;
    public static ForgeConfigSpec.ConfigValue<Boolean> OXIDIZE_SPICE_IN_CREATIVE;

    // --- SOLAR ---
    public static ForgeConfigSpec.ConfigValue<Integer> SOLAR_PANEL_MIN_PITCH;
    public static ForgeConfigSpec.ConfigValue<Integer> SOLAR_PANEL_MAX_PITCH;

    // --- BASIN ---
    public static ForgeConfigSpec.ConfigValue<Integer> MIN_BASIN_WIDTH;
    public static ForgeConfigSpec.ConfigValue<Integer> MAX_BASIN_WIDTH;
    public static ForgeConfigSpec.ConfigValue<Integer> MIN_BASIN_HEIGHT;
    public static ForgeConfigSpec.ConfigValue<Integer> MAX_BASIN_HEIGHT;

    static {
        // THIRST
        BUILDER.push("Thirst");
        BUILDER.push("Mechanics");
        STOP_REGEN_LEVEL = BUILDER.comment("The thirst level (0-20) at which health stops regenerating. Input -1 to disable this and only use the vanilla mechanic with hunger.").defineInRange("stopRegenLevel", 14, -1, 20);
        STOP_SPRINTING_LEVEL = BUILDER.comment("The thirst level (0-20) at which a player cannot sprint. Input -1 to disable this and only use the vanilla mechanic with hunger.").defineInRange("stopSprintingLevel", 8, -1, 20);
        MAX_EXHAUSTION = BUILDER.comment("Exhaustion threshold for a thirst drop (half a bar) to turn into sweat. Higher threshold means less water loss.").defineInRange("exhaustionThreshold", 5.0, 0.0, Double.MAX_VALUE);
        SPAWN_GRACE_PERIOD_TICKS = BUILDER.comment("Time in ticks (24000 ticks = 1 in-game day) that exhaustion won't tick for a player whenever they first spawn.").defineInRange("spawnGracePeriod", 12000, 0, Integer.MAX_VALUE);
        RESPAWN_GRACE_PERIOD_TICKS = BUILDER.comment("Time in ticks (24000 ticks = 1 in-game day) that exhaustion won't tick for a player whenever they respawn.").defineInRange("respawnGracePeriod", 1200, 0, Integer.MAX_VALUE);
        SWEAT_EVAPORATION_TIME = BUILDER.comment("Time in seconds for a sweat drop (half a bar) to evaporate. Sweat only evaporates when not wearing all stillsuit armor pieces.").defineInRange("sweatEvaporationTime", 60, 0, Integer.MAX_VALUE);
        DIZZINESS_WHEN_THIRSTY = BUILDER.comment("If true, a dizziness effect will render when very thirsty.").define("thirstDizziness", true);
        BUILDER.pop();
        BUILDER.pop();


        // STILLSUIT
        BUILDER.push("Stillsuit");
        BUILDER.push("Armor");
        SWEAT_PROCESS_TIME = BUILDER.comment("Default time in seconds that a stillsuit takes to process a sweat bar into water (retention process). Recommended to be set less than the sweat evaporation time for correct game behavior.").defineInRange("sweatProcessTime", 50, 0, Integer.MAX_VALUE);
        STILLSUIT_DRINK_TIME = BUILDER.comment("Time in seconds that is needed to transfer (drink) water from the stillsuit to the player.").defineInRange("stillsuitDrinkTime", 1, 0, Integer.MAX_VALUE);
        STILLSUIT_RETENTION_PERCENTAGE = BUILDER.comment(
                        "Default water retention percentage for each original Stillsuit Armor piece worn.",
                        "Sum of values should not exceed 100%",
                        "(Order: Helmet-Chestplate-Leggings-Boots)")
                .defineList("stillsuitRetentionPercentage", List.of(20, 20, 20, 20), entry -> entry instanceof Integer && (Integer) entry >= 0 && (Integer) entry <= 100);
        STILLSUIT_RETENTION_TIME = BUILDER.comment(
                        "Default retention process time reduction in seconds (upon the default sweat process time above) for each original Stillsuit Armor piece worn.",
                        "Sum of values should not exceed the default sweat process time for correct game behavior.",
                        "(Order: Helmet-Chestplate-Leggings-Boots)")
                .defineList("stillsuitRetentionTime", List.of(5, 5, 5, 5), entry -> entry instanceof Integer && (Integer) entry >= 0);
        STILLSUIT_WATER_CAPACITY = BUILDER.comment(
                        "Default amount of water, in mL (1L = 1 bucket/full water bar), that each original Stillsuit Armor piece can hold.",
                        "Capacity should be >= 0 for correct game behavior.",
                        "(Order: Helmet-Chestplate-Leggings-Boots)")
                .defineList("stillsuitWaterCapacity", List.of(2000, 2000, 2000, 2000), entry -> entry instanceof Integer && (Integer) entry >= 0);
        UPGRADED_VANILLA_STILLSUITS_NERF = BUILDER.comment(
                        "Factor by which a non-stillsuit armor, upgraded to a stillsuit, has its above stats reduced.",
                        "Range should be 0.0 - 1.0 (e.g. 0.2 * (above stats)).",
                        "Format: 'modid:material|factor' ('default' is for unspecified armors)",
                        "(Make sure to add any other stillsuit-upgradeable armors to the CAN_BECOME_STILLSUIT tag)")
                .defineList("upgradedStillsuitFactorReduction", List.of(
                        "default|0.2",
                        "minecraft:leather|0.6",
                        "minecraft:chainmail|0.1",
                        "minecraft:iron|0.4",
                        "minecraft:gold|0.4",
                        "minecraft:diamond|0.6",
                        "minecraft:netherite|0.75",
                        "minecraft:turtle|0.5"
                ), entry -> entry instanceof String && ((String) entry).contains("|"));
        BUILDER.pop();

        BUILDER.push("Upgrades");
        STILLSUIT_UPGRADES_TIME = BUILDER.comment("Time in seconds that it takes to upgrade a stillsuit (in a stillsuit upgrader) with an upgrade.").defineInRange("stillsuitUpgradesTime", 20, 0, Integer.MAX_VALUE);
        STILLSUIT_RETENTION_PERCENTAGE_UPGRADES = BUILDER.comment(
                        "Retention percentage that gets added to a stillsuit armor (base% + upgrade%) for each upgrade tier.",
                        "Range should be 0 - 100.",
                        "(Order: Iron-Gold-Diamond-Netherite)")
                .defineList("stillsuitRetentionPercentageUpgrades", List.of(2, 4, 7, 10), entry -> entry instanceof Integer && (Integer) entry >= 0 && (Integer) entry <= 100);
        STILLSUIT_RETENTION_TIME_UPGRADES = BUILDER.comment(
                        "Time reduction, in seconds, that gets added to a stillsuit armor (base(sec) - upgrade(sec)) for each upgrade tier.",
                        "(Order: Iron-Gold-Diamond-Netherite)")
                .defineList("stillsuitRetentionTimeUpgrades", List.of(1, 2, 3, 5), entry -> entry instanceof Integer && (Integer) entry >= 0);
        STILLSUIT_WATER_CAPACITY_UPGRADES = BUILDER.comment(
                        "Water capacity, in mB/mL, that gets added to a stillsuit armor (base(mL) + upgrade(mL)) for each upgrade tier.",
                        "(Order: Iron-Gold-Diamond-Netherite)")
                .defineList("stillsuitWaterCapacityUpgrades", List.of(250, 500, 750, 1000), entry -> entry instanceof Integer && (Integer) entry >= 0);
        STILLSUIT_BONUS_QUENCH_PERCENTAGE_UPGRADE = BUILDER.comment(
                        "Percentage of water added as a bonus to the stillsuit from hydration.",
                        "Half a water bar = 500mB so, for example, 20% would return a bonus of 100mB to stillsuit.",
                        "Has 1 tier only.")
                .defineInRange("stillsuitBonusQuenchPercentageUpgrade", 5, 0, 100);
        BUILDER.pop();

        BUILDER.push("Attachments");
        STILLSUIT_ATTACHMENTS_TIME = BUILDER.comment("Time in seconds that it takes to upgrade a stillsuit (in a stillsuit upgrader) with an attachment.").defineInRange("stillsuitAttachmentsTime", 40, 0, Integer.MAX_VALUE);
        STILLSUIT_HEAT_SINK_WATER = BUILDER.comment("Amount of water, in mB, that is consumed by the Heat Sink Stillsuit attachment whenever it extinguishes a player.").defineInRange("stillsuitHeatsinkWater", 500, 0, Integer.MAX_VALUE);
        STILLSUIT_STILLAID_CHANCE = BUILDER.comment("Chance that the Stillaid Stillsuit Attachment will negate any incoming damage.").defineInRange("stillsuitStillaidChance", 0.05, 0.0, 1.0);
        STILLSUIT_STILLAID_WATER = BUILDER.comment("Amount of water, in mB, that is consumed by the Stillaid Stillsuit Attachment whenever it negates damage.").defineInRange("stillsuitStillaidWater", 100, 0, Integer.MAX_VALUE);
        STILLSUIT_STILLPADS_MAX_LIMPING = BUILDER.comment("Maximum time in seconds that the limping effect may be applied when negating fall damage with the Stillpads Stillsuit Attachment from a high level. Each limping phase lasts one third of this maximum time.").defineInRange("stillsuitStillpadsMaxLimping", 15, 0, Integer.MAX_VALUE);
        STILLSUIT_CRAMPONS_CLIMBING_SPEED = BUILDER.comment("Climbing speed from the Crampons Stillsuit Attachment. For reference, ladder climbing speed is 0.15.").defineInRange("stillsuitCramponsClimbingSpeed", 0.08, 0.0, 1.0);
        STILLSUIT_KINETIC_SOLES_BOOST = BUILDER.comment("Multiplicative modifier upon the base player speed from the Kinetic Soles Stillsuit Attachment when on sand blocks. For example, 1.0 gives no speed boost while 1.3 gives 30% speed boost.").defineInRange("stillsuitKineticSolesBoost", 1.2, 1.0, 10.0);
        BUILDER.pop();
        BUILDER.pop();


        // TRANSMUTATION
        BUILDER.push("Transmutation");
        POT_BOIL_TIME = BUILDER.comment("Time in seconds that a boiling pot inside a vanilla campfire takes to boil the water.").defineInRange("potBoilTime", 60, 0, Integer.MAX_VALUE);
        SPICY_POT_SPEEDUP = BUILDER.comment("How much faster a spicy campfire boils water (1.0x is the same as the vanilla campfire).").defineInRange("spicyCampfireSpeedup", 2.0, 1.0, Double.MAX_VALUE);
        MINIMUM_PURIFIED_WATER_TEMPERATURE = BUILDER.comment("The required minimum temperature in Celsius that is needed to boil Dirty Water to Purified Water. Also the minimum temperature to process item recipes in it. Sets the vanilla campfire's temperature to this as well!").defineInRange("purifiedWaterTemperature", 100, 50, 1000);
        MINIMUM_SPICE_LIQUIDS_TEMPERATURE = BUILDER.comment("The required minimum temperature in Celsius that is needed to transmutate Purified Water to either Spice Resin or Spice Essence. Also the minimum temperature to process item recipes in it. Sets the spicy campfire's temperature to this as well!").defineInRange("spiceLiquidsTemperature", 300, 50, 10000);
        SPICE_WEAVING_CONVERGENCE_TICKS = BUILDER.comment("The required total time, in ticks, that it takes to converge an item via spice weaving, whether its a bounded spice mass and any other item.").defineInRange("spiceWeavingConvergenceTime", 200, 0, Integer.MAX_VALUE);
        INIT_BOILING_WITH_CAMPFIRE_RECIPES = BUILDER.comment("If true, boiling recipes will be initialized with all campfire recipes but with a half cook time. Custom JSON boiling recipes will not be affected or overridden.").define("initBoilingWithCampfireRecipes", true);
        CAMPFIRE_POT_BLACKLISTED_ITEMS = BUILDER.comment("Items that are not allowed to go inside a campfire pot block. Useful for quality of life to prevent adding items like water bottles when filling up a campfire pot. Items added here will not be in a transmutation recipe.")
                .defineList("campfirePotBlacklistedItems", List.of(
                        "minecraft:potion",
                        "minecraft:glass_bottle",
                        "minecraft:flint_and_steel",
                        "duned:spice_melange_fresh",
                        "duned:spice_melange_oxidized",
                        "duned:purified_water_bottle",
                        "#forge:tools"
                ), entry -> entry instanceof String);
        BUILDER.pop();


        // SPICE
        BUILDER.push("Spice");
        SPICY_CAMPFIRE_BURN_TIME = BUILDER.comment("Time in seconds that a spicy campfire will stay lit until it burns out.").defineInRange("spicyCampfireBurnTime", 600, 0, Integer.MAX_VALUE);
        OXIDIZE_SPICE_IN_CREATIVE = BUILDER.comment("Should Fresh Spice Melange continue oxidizing when in creative/spectator mode?").define("oxidizeInCreative", false);
        BUILDER.pop();


        // SOLAR
        BUILDER.push("Solar");
        SOLAR_PANEL_MIN_PITCH = BUILDER.comment("Minimum allowed pitch angle (in degrees) for a solar panel to be active.").defineInRange("solarPanelMinPitch", 15, 0, 90);
        SOLAR_PANEL_MAX_PITCH = BUILDER.comment("Maximum allowed pitch angle (in degrees) for a solar panel to be active.").defineInRange("solarPanelMaxPitch", 60, 0, 90);
        BUILDER.pop();


        // BASIN
        BUILDER.push("Basin");
        MIN_BASIN_WIDTH = BUILDER.comment("Minimum interior width (X or Z axis) of the multi-block basin.").defineInRange("minBasinWidth", 3, 2, 6);
        MAX_BASIN_WIDTH = BUILDER.comment("Maximum interior width (X or Z axis) of the multi-block basin.").defineInRange("maxBasinWidth", 24, 3, 32);
        MIN_BASIN_HEIGHT = BUILDER.comment("Minimum interior height (Y axis) of the multi-block basin.").defineInRange("minBasinHeight", 3, 2, 6);
        MAX_BASIN_HEIGHT = BUILDER.comment("Maximum interior height (Y axis) of the multi-block basin.").defineInRange("maxBasinHeight", 24, 3, 32);
        BUILDER.pop();

        SPEC = BUILDER.build();
    }
}