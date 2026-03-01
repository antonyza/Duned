package com.antonyza.duned.util;


import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.List;

public class GeneralUtils {
    public static int capInside(int min, int x, int max){
        return Math.max(min, Math.min(max, x));
    }
    public static float capInside(float min, float x, float max){
        return Math.max(min, Math.min(max, x));
    }
    public static double capInside(double min, double x, double max){
        return Math.max(min, Math.min(max, x));
    }

    public static void addModNameToTooltip(List<Component> tooltipComponents, int index){
        tooltipComponents.add(index, Component.literal("Duned")
                .withStyle(ChatFormatting.BLUE)
                .withStyle(ChatFormatting.ITALIC));
    }
}
