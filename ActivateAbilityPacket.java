package com.elementalmastery.network;

import com.elementalmastery.ability.AbilityManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ActivateAbilityPacket(int slot) {
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(slot);
    }

    public static ActivateAbilityPacket decode(FriendlyByteBuf buffer) {
        return new ActivateAbilityPacket(buffer.readVarInt());
    }

    public static void handle(ActivateAbilityPacket packet, Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player != null) {
            AbilityManager.activate(player, packet.slot());
        }
    }
}
