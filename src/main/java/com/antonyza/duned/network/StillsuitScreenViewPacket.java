package com.antonyza.duned.network;

import com.antonyza.duned.capabilities.ModCapabilities;
import com.antonyza.duned.thirst.ThirstData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class StillsuitScreenViewPacket {
    private final boolean isOpen;

    public StillsuitScreenViewPacket(boolean isOpen) {
        this.isOpen = isOpen;
    }

    public StillsuitScreenViewPacket(FriendlyByteBuf buf) {
        this.isOpen = buf.readBoolean();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(this.isOpen);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                player.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(thirst -> {
                    if (thirst instanceof ThirstData thirstData) {
                        thirstData.getStillsuitProcess().isScreenOpen = this.isOpen;

                        // If opening force a sync immediately so the bar jumps to the correct spot
                        if (this.isOpen) {
                            thirstData.getStillsuitProcess().syncStillsuitProcessData(player);
                        }
                    }
                });
            }
        });
        context.setPacketHandled(true);
        return true;
    }
}