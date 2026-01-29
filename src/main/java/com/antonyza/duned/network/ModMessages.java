package com.antonyza.duned.network;

import com.antonyza.duned.DunedMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModMessages{
    private static SimpleChannel INSTANCE;

    private static int packetId = 0;
    private static int id(){
        return packetId++;
    }

    public static void register(){
        SimpleChannel net = NetworkRegistry.ChannelBuilder
                .named(ResourceLocation.fromNamespaceAndPath(DunedMod.MOD_ID, "messages"))
                .networkProtocolVersion(() -> "1.0")
                .clientAcceptedVersions(s -> true)
                .serverAcceptedVersions(s -> true)
                .simpleChannel();
        INSTANCE = net;

        net.messageBuilder(ThirstPacketHandler.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(ThirstPacketHandler::new)
                .encoder(ThirstPacketHandler::encode)
                .consumerMainThread(ThirstPacketHandler::handle)
                .add();

        net.messageBuilder(StillsuitPacketHandler.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(StillsuitPacketHandler::new)
                .encoder(StillsuitPacketHandler::encode)
                .consumerMainThread(StillsuitPacketHandler::handle)
                .add();

        net.messageBuilder(StillsuitScreenViewPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(StillsuitScreenViewPacket::new)
                .encoder(StillsuitScreenViewPacket::encode)
                .consumerMainThread(StillsuitScreenViewPacket::handle)
                .add();

        net.messageBuilder(StillsuitDrinkPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(StillsuitDrinkPacket::new)
                .encoder(StillsuitDrinkPacket::encode)
                .consumerMainThread(StillsuitDrinkPacket::handle)
                .add();
    }

    public static void sendToPlayer(Object message, ServerPlayer player){
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static void sendToServer(Object message){
        INSTANCE.send(PacketDistributor.SERVER.noArg(), message);
    }
}