package com.antonyza.duned.network;

import com.antonyza.duned.capabilities.ModCapabilities;
import com.antonyza.duned.thirst.ThirstData;
import com.antonyza.duned.util.StillsuitUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class StillsuitDrinkPacket {
    public StillsuitDrinkPacket(){}

    public StillsuitDrinkPacket(FriendlyByteBuf buf){}

    public void encode(FriendlyByteBuf buf){}

    public boolean handle(Supplier<NetworkEvent.Context> supplier){
        NetworkEvent.Context context = supplier.get();

        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();

            if (player != null){
                player.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(thirst -> {
                    if (thirst instanceof ThirstData thirstData){
                        int waterStored = StillsuitUtils.getTotalWaterStored(player);
                        int thirstLevel = thirstData.getThirstLevel();

                        if (waterStored >= 500 && thirstLevel < 20){
                            thirstData.getStillsuitProcess().drinking = true;
                        }
                    }
                });
            }
        });

        context.setPacketHandled(true);
        return true;
    }
}
