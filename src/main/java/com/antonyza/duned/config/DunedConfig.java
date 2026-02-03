package com.antonyza.duned.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public class DunedConfig {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    public static ForgeConfigSpec.ConfigValue<List<? extends String>> DRINKABLE_ITEMS;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> POTION_THIRST_VALUES;
    public static ForgeConfigSpec.ConfigValue<List<? extends Integer>> STILLSUIT_RETENTION_PERCENTAGE;
    public static ForgeConfigSpec.ConfigValue<List<? extends Integer>> STILLSUIT_RETENTION_TIME;
    public static ForgeConfigSpec.ConfigValue<List<? extends Integer>> STILLSUIT_WATER_CAPACITY;
    public static ForgeConfigSpec.ConfigValue<Integer> SWEAT_EVAPORATION_TIME;
    public static ForgeConfigSpec.ConfigValue<Integer> SWEAT_PROCESS_TIME;
    public static ForgeConfigSpec.ConfigValue<Integer> STILLSUIT_DRINK_TIME;
    public static ForgeConfigSpec.DoubleValue MAX_EXHAUSTION;
    public static ForgeConfigSpec.ConfigValue<Integer> STOP_REGEN_LEVEL;
    public static ForgeConfigSpec.ConfigValue<Integer> STOP_SPRINTING_LEVEL;
    public static ForgeConfigSpec.ConfigValue<Boolean> DIZZINESS_WHEN_THIRSTY;
    public static ForgeConfigSpec.ConfigValue<Integer> SPICE_OXIDATION_DAYS;

    static {
        // THIRST
        BUILDER.push("Thirst");

        BUILDER.push("Mechanics");
        STOP_REGEN_LEVEL = BUILDER.comment("The thirst level (0-20) at which health stops regenerating. Input -1 to disable this and only use the vanilla mechanic with hunger.").defineInRange("stopRegenLevel", 14, -1, 20);
        STOP_SPRINTING_LEVEL = BUILDER.comment("The thirst level (0-20) at which a player cannot sprint. Input -1 to disable this and only use the vanilla mechanic with hunger.").defineInRange("stopSpringLevel", 8, -1, 20);
        MAX_EXHAUSTION = BUILDER.comment("Exhaustion threshold for a thirst drop (half a bar) to turn into sweat. Higher threshold means less water loss.").defineInRange("exhaustionThreshold", 5.0F, 0.0F, Double.MAX_VALUE);
        SWEAT_EVAPORATION_TIME = BUILDER.comment("Time in seconds for a sweat drop (half a bar) to evaporate. Sweat only evaporates when not wearing all stillsuit armor pieces.").defineInRange("sweatEvaporationTime", 60, 0, Integer.MAX_VALUE);
        DIZZINESS_WHEN_THIRSTY = BUILDER.comment("If true, a dizziness effect will render when very thirsty.").define("thirstDizziness", true);
        BUILDER.pop();

        BUILDER.push("Drinkables");
        DRINKABLE_ITEMS = BUILDER.comment("List of items that can restore thirst.", "Format: 'modid:item|thirst_value'")
                .defineList("drinkable_items", List.of(
                        "minecraft:apple|1",
                        "minecraft:golden_apple|4",
                        "minecraft:enchanted_golden_apple|10",
                        "minecraft:melon_slice|2",
                        "minecraft:sweet_berries|1",
                        "minecraft:baked_potato|-1",
                        "minecraft:poisonous_potato|-2",
                        "minecraft:dried_kelp|-1",
                        "minecraft:beef|-1",
                        "minecraft:cooked_beef|-2",
                        "minecraft:porkchop|-1",
                        "minecraft:cooked_porkchop|-2",
                        "minecraft:mutton|-1",
                        "minecraft:cooked_mutton|-2",
                        "minecraft:chicken|-1",
                        "minecraft:cooked_chicken|-2",
                        "minecraft:rabbit|-1",
                        "minecraft:cooked_rabbit|-2",
                        "minecraft:cod|4",
                        "minecraft:cooked_cod|2",
                        "minecraft:salmon|4",
                        "minecraft:cooked_salmon|2",
                        "minecraft:tropical_fish|4",
                        "minecraft:pufferfish|-1",
                        "minecraft:bread|-2",
                        "minecraft:cake|2",
                        "minecraft:pumpkin_pie|2",
                        "minecraft:rotten_flesh|-3",
                        "minecraft:spider_eye|1",
                        "minecraft:mushroom_stew|3",
                        "minecraft:beetroot_soup|3",
                        "minecraft:rabbit_stew|4",
                        "minecraft:milk_bucket|2",
                        "minecraft:honey_bottle|1"
                ), entry -> entry instanceof String);

        POTION_THIRST_VALUES = BUILDER.comment("List of potions that can restore thirst.", "Format: 'modid:potion|thirst_value'")
                .defineList("potionThirstValues", List.of(
                        // === BASE POTIONS ===
                        "minecraft:water|6",
                        "minecraft:mundane|2",
                        "minecraft:thick|2",
                        "minecraft:awkward|1",

                        // === NIGHT VISION ===
                        "minecraft:night_vision|1",
                        "minecraft:long_night_vision|2",

                        // === INVISIBILITY ===
                        "minecraft:invisibility|1",
                        "minecraft:long_invisibility|2",

                        // === LEAPING (Jump Boost) ===
                        "minecraft:leaping|1",
                        "minecraft:long_leaping|2",
                        "minecraft:strong_leaping|3",

                        // === FIRE RESISTANCE ===
                        "minecraft:fire_resistance|0",
                        "minecraft:long_fire_resistance|0",

                        // === SWIFTNESS (Speed) ===
                        "minecraft:swiftness|1",
                        "minecraft:long_swiftness|2",
                        "minecraft:strong_swiftness|2",

                        // === SLOWNESS ===
                        "minecraft:slowness|1",
                        "minecraft:long_slowness|1",
                        "minecraft:strong_slowness|1",

                        // === WATER BREATHING ===
                        "minecraft:water_breathing|4",
                        "minecraft:long_water_breathing|6",

                        // === HEALING (Instant Health) ===
                        "minecraft:healing|1",
                        "minecraft:strong_healing|2",

                        // === HARMING (Instant Damage) ===
                        "minecraft:harming|-1",
                        "minecraft:strong_harming|-2",

                        // === POISON ===
                        "minecraft:poison|-1",
                        "minecraft:long_poison|-2",
                        "minecraft:strong_poison|-3",

                        // === REGENERATION ===
                        "minecraft:regeneration|1",
                        "minecraft:long_regeneration|2",
                        "minecraft:strong_regeneration|3",

                        // === STRENGTH ===
                        "minecraft:strength|1",
                        "minecraft:long_strength|1",
                        "minecraft:strong_strength|1",

                        // === WEAKNESS ===
                        "minecraft:weakness|-1",
                        "minecraft:long_weakness|-1",

                        // === LUCK ===
                        "minecraft:luck|1",

                        // === TURTLE MASTER ===
                        "minecraft:turtle_master|2",
                        "minecraft:long_turtle_master|3",
                        "minecraft:strong_turtle_master|4",

                        // === SLOW FALLING ===
                        "minecraft:slow_falling|1",
                        "minecraft:long_slow_falling|1"

                ), entry -> entry instanceof String);
        BUILDER.pop();

        BUILDER.pop();



        // STILLSUIT
        BUILDER.push("Stillsuit");

        BUILDER.push("Mechanics");
        SWEAT_PROCESS_TIME = BUILDER.comment("Default time in seconds that a stillsuit takes to process a sweat bar into water (retention process). Recommended that it set less than the sweat evaporation time for correct game behavior.").defineInRange("sweatProcessTime", 50, 0, Integer.MAX_VALUE);
        STILLSUIT_DRINK_TIME = BUILDER.comment("Time in seconds that is needed to transfer (drink) water from the stillsuit to the player.").defineInRange("stillsuitDrinkTime", 1, 0, Integer.MAX_VALUE);
        STILLSUIT_RETENTION_PERCENTAGE = BUILDER.comment
                        ("Default water retention percentage for each Stillsuit Armor piece worn.",
                                "Sum of values should not exceed 100%",
                                "(Order: Helmet-Chestplate-Leggings-Boots)")
                .defineList("stillsuitRetentionPercentage", List.of(
                        20,
                        20,
                        20,
                        20
                ), entry-> entry instanceof Integer && (Integer) entry >= 0 && (Integer) entry <= 100);

        STILLSUIT_RETENTION_TIME = BUILDER.comment
                        ("Default retention process time reduction in seconds (upon the default sweat process time above) for each Stillsuit Armor piece worn.",
                                "Sum of values should not exceed the default process time for correct game behavior.",
                                "(Order: Helmet-Chestplate-Leggings-Boots)")
                .defineList("stillsuitRetentionTime", List.of(
                        5,
                        5,
                        5,
                        5
                ), entry -> entry instanceof Integer && (Integer) entry >= 0);

        STILLSUIT_WATER_CAPACITY = BUILDER.comment
                        ("Default amount of water, in mL (1L = 1 bucket/full water bar), that each Stillsuit Armor piece can hold.",
                                "Capacity should be >= 0 for correct game behavior.",
                                "(Order: Helmet-Chestplate-Leggings-Boots)")
                .defineList("stillsuitWaterCapacity", List.of(
                        2000,
                        2000,
                        2000,
                        2000
                ), entry -> entry instanceof Integer && (Integer) entry >= 0);
        BUILDER.pop();




        // SPICE
        BUILDER.push("General");
        SPICE_OXIDATION_DAYS = BUILDER.comment("Time in days that a spice melange takes to fully oxidize when in inventory.").defineInRange("spiceOxidationTime", 1, 0, Integer.MAX_VALUE);

        BUILDER.pop();



        BUILDER.pop();
        SPEC = BUILDER.build();
    }
}
