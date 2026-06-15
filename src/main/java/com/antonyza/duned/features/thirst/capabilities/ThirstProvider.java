package com.antonyza.duned.features.thirst.capabilities;

import com.antonyza.duned.registry.ModCapabilities;
import com.antonyza.duned.features.thirst.IThirst;
import com.antonyza.duned.features.thirst.ThirstData;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ThirstProvider implements ICapabilitySerializable<CompoundTag> {
    private final ThirstData thirst = new ThirstData();

    private final LazyOptional<IThirst> optional = LazyOptional.of(() -> (IThirst) thirst);

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side){
        if (cap == ModCapabilities.PLAYER_THIRST){
            return optional.cast();
        }
        return LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag rootTag = new CompoundTag();
        thirst.saveNBTData(rootTag);
        return rootTag;
    }

    @Override
    public void deserializeNBT(CompoundTag rootTag) {
        thirst.loadNBTData(rootTag);
    }

}