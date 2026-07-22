package com.antonyza.duned.features.heat;

public interface IHeatBlock {

    // --- STATE ---
    double getTemperature();
    void setTemperature(double temp);

    default int getIntTemperature() {
        return (int) Math.round(getTemperature());
    }

    // --- CONFIGURATION ---
    default double getMaxTemperature() { return 1000.0; }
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
        double cappedTarget = Math.min(targetTemp, getMaxTemperature());

        // heat up, cool down or stay in the same temperature
        if (currentTemperature < cappedTarget) {
            setTemperature(Math.min(cappedTarget, currentTemperature + getHeatupRate()));
        } else if (currentTemperature > cappedTarget) {
            setTemperature(Math.max(cappedTarget, currentTemperature - getCooldownRate()));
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