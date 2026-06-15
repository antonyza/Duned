package com.antonyza.duned.features.thirst.network;

import com.antonyza.duned.registry.ModCapabilities;
import com.antonyza.duned.features.thirst.ThirstData;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public class ThirstPacketHandler {
    private final int thirst;
    private final int sweat;
    private final int sweatEvaporationTicks;
    private final float exhaustion;

    public ThirstPacketHandler(int thirst, int sweat, int sweatEvaporationTicks, float exhaustion) {
        this.thirst = thirst;
        this.sweat = sweat;
        this.sweatEvaporationTicks = sweatEvaporationTicks;
        this.exhaustion = exhaustion;
    }

    public ThirstPacketHandler(FriendlyByteBuf buffer) {
        this.thirst = buffer.readInt();
        this.sweat = buffer.readInt();
        this.sweatEvaporationTicks = buffer.readInt();
        this.exhaustion = buffer.readFloat();

    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeInt(this.thirst);
        buffer.writeInt(this.sweat);
        buffer.writeInt(this.sweatEvaporationTicks);
        buffer.writeFloat(this.exhaustion);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();

        context.enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                ClientThirstSyncMessage.handlePacket(this.thirst, this.sweat, this.sweatEvaporationTicks, this.exhaustion);
            });
        });

        context.setPacketHandled(true);
        return true;
    }
}

@OnlyIn(Dist.CLIENT)
class ClientThirstSyncMessage {
    public static void handlePacket(int thirst, int sweat, int sweatEvaporationTicks,float exhaustion) {
        Player player = Minecraft.getInstance().player;

        if (player != null) {
            player.getCapability(ModCapabilities.PLAYER_THIRST).ifPresent(cap -> {
                if (cap instanceof ThirstData thirstData) {
                    thirstData.updateFromClientPacket(thirst, sweat, sweatEvaporationTicks, exhaustion);
                }
            });
        }
    }
}