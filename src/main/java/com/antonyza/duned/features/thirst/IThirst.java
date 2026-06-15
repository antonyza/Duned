package com.antonyza.duned.features.thirst;

import com.antonyza.duned.features.stillsuit.StillsuitProcess;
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
    void setSweatLevel(int sweatLevel);
    int getSweatEvaporationTicks();
    void setSweatEvaporationTicks(int sweatEvaporationTicks);
    boolean willEvaporateSweat(Player player);
    StillsuitProcess getStillsuitProcess();

    void updateFromClientPacket(int thirst, int sweat, int sweatEvaporationTicks, float exhaustion);

    boolean isThirstFull();
    boolean isThirstEmpty();

    void drink(ServerPlayer player, int thirstValue);
    void tick(Player player);

    void copyFrom(ThirstData cap);
    void loadNBTData(CompoundTag compoundTag);
    void saveNBTData(CompoundTag compoundTag);
}