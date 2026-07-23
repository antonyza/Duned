package com.antonyza.duned.features.heat;

import com.antonyza.duned.features.general.GeneralUtils;

public interface IHeatBlock {

    // --- STATE ---
    double getTemperature();
    void setTemperature(double temp);

    default int getIntTemperature() {
        return (int) Math.round(getTemperature());
    }

    // --- CONFIGURATION ---
    default double getMaxTemperature() { return 1000.0; }
    default double getMinTemperature() { return HeatUtils.MIN_TEMP; }
    default double getHeatupRate() { return 2.0; }   // °C per tick
    default double getCooldownRate() { return 1.0; } // °C per tick

    // --- HEAT OUTPUT ---
    default double getHeatOutput() {
        return getTemperature();
    }

    // --- TICK LOGIC ---
    default void tickHeat(double targetTemp, Runnable onIntegerChange) {
        double currentTemperature = getTemperature();
        int currentTemperatureInt = getIntTemperature();
        double clampedTarget = GeneralUtils.clamp(getMinTemperature(), targetTemp, getMaxTemperature());

        // heat up, cool down or stay in the same temperature
        if (currentTemperature < clampedTarget) {
            setTemperature(Math.min(clampedTarget, currentTemperature + getHeatupRate()));
        } else if (currentTemperature > clampedTarget) {
            setTemperature(Math.max(clampedTarget, currentTemperature - getCooldownRate()));
        }
        int newTemperatureInt = getIntTemperature();

        // runnable if integer changed
        if (onIntegerChange != null && currentTemperatureInt != newTemperatureInt) {
            onIntegerChange.run();
        }
    }

    default void tickHeat(double targetTemp) {
        tickHeat( targetTemp, null);
    }
}