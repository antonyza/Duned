package com.antonyza.duned.network;

import com.antonyza.duned.capabilities.ModCapabilities;
import com.antonyza.duned.thirst.StillsuitProcess;
import com.antonyza.duned.thirst.ThirstData;
import com.antonyza.duned.util.StillsuitUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class StillsuitActionPacket {
    public enum Action {
        DRINK,
        VIEW_SCREEN,
        PAUSE
    }

    private final Action action;
    private final boolean actionState;

    public StillsuitActionPacket(Action action, boolean actionState) {
        this.action = action;
        this.actionState = actionState;
    }

    public StillsuitActionPacket(FriendlyByteBuf buf) {
        this.action = buf.readEnum(Action.class);
        this.actionState = buf.readBoolean();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeEnum(this.action);
        buf.writeBoolean(this.actionState);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }

            player.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(thirst -> {
                if (thirst instanceof ThirstData thirstData){
                    StillsuitProcess stillsuitProcess = thirstData.getStillsuitProcess();

                    switch (this.action) {
                        case DRINK: stillsuitProcess.setDrinking(player, actionState); break;
                        case VIEW_SCREEN: stillsuitProcess.setScreenOpen(player, actionState); break;
                        case PAUSE: stillsuitProcess.pauseSweatProcess(player, actionState); break;
                    }
                }
            });
        });

        context.setPacketHandled(true);
        return true;
    }
}
