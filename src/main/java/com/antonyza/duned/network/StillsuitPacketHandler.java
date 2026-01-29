package com.antonyza.duned.network;

import com.antonyza.duned.capabilities.ModCapabilities;
import com.antonyza.duned.thirst.ThirstData;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public class StillsuitPacketHandler {
    private final int sweatProcessTicks;
    private final boolean drinking;
    private final int drinkingTicks;

    public StillsuitPacketHandler(int sweatProcessTicks, boolean drinking, int drinkingTicks) {
        this.sweatProcessTicks = sweatProcessTicks;
        this.drinking = drinking;
        this.drinkingTicks = drinkingTicks;
    }

    public StillsuitPacketHandler(FriendlyByteBuf buffer) {
        this.sweatProcessTicks = buffer.readInt();
        this.drinking = buffer.readBoolean();
        this.drinkingTicks = buffer.readInt();
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeInt(this.sweatProcessTicks);
        buffer.writeBoolean(this.drinking);
        buffer.writeInt(this.drinkingTicks);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();

        context.enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                ClientStillsuitSyncMessage.handlePacket(this.sweatProcessTicks, this.drinking, this.drinkingTicks);
            });
        });

        context.setPacketHandled(true);
        return true;
    }
}

@OnlyIn(Dist.CLIENT)
class ClientStillsuitSyncMessage {
    public static void handlePacket(int sweatProcessTicks, boolean drinking, int drinkingTicks) {
        Player player = Minecraft.getInstance().player;

        if (player != null) {
            player.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(cap -> {
                if (cap instanceof ThirstData thirstData) {
                    thirstData.getStillsuitProcess().setSweatProcessTicks(sweatProcessTicks);
                    thirstData.getStillsuitProcess().drinking = drinking;
                    thirstData.getStillsuitProcess().setDrinkingTicks(drinkingTicks);
                }
            });
        }
    }
}