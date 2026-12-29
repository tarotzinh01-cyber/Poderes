package com.elementalmastery.network;

import com.elementalmastery.client.ClientElementData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Servidor -> cliente: estado completo dos dados do próprio jogador. */
public record SyncElementDataPacket(CompoundTag data) {
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeNbt(data);
    }

    public static SyncElementDataPacket decode(FriendlyByteBuf buffer) {
        CompoundTag tag = buffer.readNbt();
        return new SyncElementDataPacket(tag == null ? new CompoundTag() : tag);
    }

    public static void handle(SyncElementDataPacket packet, Supplier<NetworkEvent.Context> context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientElementData.update(packet.data()));
    }
}
