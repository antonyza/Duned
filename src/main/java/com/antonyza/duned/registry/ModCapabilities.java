package com.antonyza.duned.registry;

import com.antonyza.duned.features.thirst.IThirst;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

public class ModCapabilities {
    public static final Capability<IThirst> PLAYER_THIRST = CapabilityManager.get(new CapabilityToken<IThirst>() {});
}