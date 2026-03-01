package com.antonyza.duned.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public class Drinkables {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    public static ForgeConfigSpec.ConfigValue<List<? extends String>> DRINKABLE_ITEMS;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> POTION_THIRST_VALUES;

    static {
        BUILDER.push("Drinkables");
        DRINKABLE_ITEMS = BUILDER.comment("List of items that can restore thirst.", "Format: 'modid:item|thirst_value'")
                .defineList("drinkable_items", List.of(
                        "minecraft:apple|1",
                        "minecraft:golden_apple|2",
                        "minecraft:enchanted_golden_apple|4",
                        "minecraft:melon_slice|1",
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
                        "minecraft:cod|2",
                        "minecraft:cooked_cod|-1",
                        "minecraft:salmon|2",
                        "minecraft:cooked_salmon|-1",
                        "minecraft:tropical_fish|2",
                        "minecraft:pufferfish|-1",
                        "minecraft:bread|-2",
                        "minecraft:cake|1",
                        "minecraft:pumpkin_pie|1",
                        "minecraft:rotten_flesh|-3",
                        "minecraft:spider_eye|1",
                        "minecraft:mushroom_stew|3",
                        "minecraft:beetroot_soup|3",
                        "minecraft:rabbit_stew|3",
                        "minecraft:milk_bucket|1",
                        "minecraft:honey_bottle|1",
                        "duned:boiled_water_bottle|2",
                        "duned:spicy_stew_fresh|-1"
                ), entry -> entry instanceof String && ((String)entry).contains("|"));

        POTION_THIRST_VALUES = BUILDER.comment("List of potions that can restore thirst.", "Format: 'modid:potion|thirst_value'")
                .defineList("potionThirstValues", List.of(
                        // === BASE POTIONS ===
                        "minecraft:water|-1",
                        "minecraft:mundane|-1",
                        "minecraft:thick|-1",
                        "minecraft:awkward|-1",

                        // === NIGHT VISION ===
                        "minecraft:night_vision|-1",
                        "minecraft:long_night_vision|-1",

                        // === INVISIBILITY ===
                        "minecraft:invisibility|-1",
                        "minecraft:long_invisibility|-1",

                        // === LEAPING (Jump Boost) ===
                        "minecraft:leaping|-1",
                        "minecraft:long_leaping|-1",
                        "minecraft:strong_leaping|-1",

                        // === FIRE RESISTANCE ===
                        "minecraft:fire_resistance|-1",
                        "minecraft:long_fire_resistance|-1",

                        // === SWIFTNESS (Speed) ===
                        "minecraft:swiftness|-1",
                        "minecraft:long_swiftness|-1",
                        "minecraft:strong_swiftness|-1",

                        // === SLOWNESS ===
                        "minecraft:slowness|-1",
                        "minecraft:long_slowness|-1",
                        "minecraft:strong_slowness|-1",

                        // === WATER BREATHING ===
                        "minecraft:water_breathing|-1",
                        "minecraft:long_water_breathing|-1",

                        // === HEALING (Instant Health) ===
                        "minecraft:healing|-1",
                        "minecraft:strong_healing|-1",

                        // === HARMING (Instant Damage) ===
                        "minecraft:harming|-1",
                        "minecraft:strong_harming|-1",

                        // === POISON ===
                        "minecraft:poison|-1",
                        "minecraft:long_poison|-1",
                        "minecraft:strong_poison|-1",

                        // === REGENERATION ===
                        "minecraft:regeneration|-1",
                        "minecraft:long_regeneration|-1",
                        "minecraft:strong_regeneration|-1",

                        // === STRENGTH ===
                        "minecraft:strength|-1",
                        "minecraft:long_strength|-1",
                        "minecraft:strong_strength|-1",

                        // === WEAKNESS ===
                        "minecraft:weakness|-1",
                        "minecraft:long_weakness|-1",

                        // === LUCK ===
                        "minecraft:luck|-1",

                        // === TURTLE MASTER ===
                        "minecraft:turtle_master|1",
                        "minecraft:long_turtle_master|1",
                        "minecraft:strong_turtle_master|1",

                        // === SLOW FALLING ===
                        "minecraft:slow_falling|-1",
                        "minecraft:long_slow_falling|-1"

                ), entry -> entry instanceof String && ((String)entry).contains("|"));
        BUILDER.pop();
        SPEC = BUILDER.build();
    }
}
