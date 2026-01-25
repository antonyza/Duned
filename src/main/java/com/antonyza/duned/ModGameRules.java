package com.antonyza.duned;

import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameRules.BooleanValue;
import net.minecraft.world.level.GameRules.Category;
import net.minecraft.world.level.GameRules.Key;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.lang.reflect.Method;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModGameRules {
    public static Key<BooleanValue> THIRST_SLOW;

    public static void register(){
        THIRST_SLOW = createBooleanRule("thirstSlow", Category.PLAYER, true);
    }

    @SuppressWarnings("unchecked")
    private static Key<BooleanValue> createBooleanRule(String name, Category category, boolean defaultValue) {
        try{
            Method registerMethod = ObfuscationReflectionHelper.findMethod(GameRules.class,"register", String.class, Category.class, GameRules.Type.class);
            registerMethod.setAccessible(true);

            return (Key<BooleanValue>) registerMethod.invoke(null, name, category, BooleanValue.create(defaultValue));
        } catch (Exception e){
            throw new RuntimeException("Failed to register rule " + name, e);
        }
    }
}