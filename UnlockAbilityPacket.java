package com.elementalmastery.network;

import com.elementalmastery.ability.Ability;
import com.elementalmastery.ability.AbilityManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record UnlockAbilityPacket(Ability ability) {
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeEnum(ability);
    }

    public static UnlockAbilityPacket decode(FriendlyByteBuf buffer) {
        return new UnlockAbilityPacket(buffer.readEnum(Ability.class));
    }

    public static void handle(UnlockAbilityPacket packet, Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player != null) {
            AbilityManager.unlock(player, packet.ability());
        }
    }
}
