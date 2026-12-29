package com.elementalmastery.network;

import com.elementalmastery.ElementalMastery;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String PROTOCOL = "2";

    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ElementalMastery.id("main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals);

    private ModNetwork() {}

    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(SyncElementDataPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncElementDataPacket::encode)
                .decoder(SyncElementDataPacket::decode)
                .consumerMainThread(SyncElementDataPacket::handle)
                .add();
        CHANNEL.messageBuilder(ActivateAbilityPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ActivateAbilityPacket::encode)
                .decoder(ActivateAbilityPacket::decode)
                .consumerMainThread(ActivateAbilityPacket::handle)
                .add();
        CHANNEL.messageBuilder(UnlockAbilityPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(UnlockAbilityPacket::encode)
                .decoder(UnlockAbilityPacket::decode)
                .consumerMainThread(UnlockAbilityPacket::handle)
                .add();
    }

    public static void sendToServer(Object packet) {
        CHANNEL.sendToServer(packet);
    }

    public static void sendToPlayer(Object packet, ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }
}
