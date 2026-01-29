package com.antonyza.duned.util;

public class GeneralUtils {
    public static int capInside(int min, int x, int max){
        return Math.max(min, Math.min(max, x));
    }
    public static float capInside(float min, float x, float max){
        return Math.max(min, Math.min(max, x));
    }
}
