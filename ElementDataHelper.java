package com.elementalmastery.capability;

import com.elementalmastery.data.PlayerElementData;
import com.elementalmastery.network.ModNetwork;
import com.elementalmastery.network.SyncElementDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.util.LazyOptional;

import java.util.function.Consumer;

/** Ponto de entrada para ler e alterar dados. Comandos e eventos devem usar modify(). */
public final class ElementDataHelper {
    private ElementDataHelper() {}

    public static LazyOptional<PlayerElementData> get(Player player) {
        return player.getCapability(ModCapabilities.ELEMENT_DATA);
    }

    public static void modify(ServerPlayer player, Consumer<PlayerElementData> change) {
        get(player).ifPresent(data -> {
            change.accept(data);
            sync(player);
        });
    }

    public static void sync(ServerPlayer player) {
        get(player).ifPresent(data ->
                ModNetwork.sendToPlayer(new SyncElementDataPacket(data.save()), player));
    }
}
