package com.antonyza.duned.util;

public class GeneralUtils {
    // math clamp (min <= x <= max)
    public static int clamp(int min, int x, int max){
        return Math.max(min, Math.min(max, x));
    }
    public static float clamp(float min, float x, float max){
        return Math.max(min, Math.min(max, x));
    }
    public static double clamp(double min, double x, double max){
        return Math.max(min, Math.min(max, x));
    }
}
