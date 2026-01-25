package com.antonyza.duned.thirst;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public interface IThirst {
    int getThirstLevel();
    int getLastThirstLevel();
    void setThirstLevel(int thirstLevel);

    float getExhaustionLevel();
    void setExhaustionLevel(float exhaustionLevel);
    void addExhaustionLevel(float exhaustionLevel);

    int getSweatLevel();
    int getLastSweatLevel();
    void setSweatLevel(int sweatLevel);
    int getSweatTickTimer();
    int getSweatProcessTimer();

    boolean isThirstFull();
    boolean isThirstEmpty();

    void drink(int thirstValue, ServerPlayer player);
    void tick(Player player);

    void copyFrom(ThirstData cap);
    void loadNBTData(CompoundTag compoundTag);
    void saveNBTData(CompoundTag compoundTag);
}