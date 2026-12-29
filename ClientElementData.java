package com.elementalmastery.client;

import com.elementalmastery.ElementalMastery;
import com.elementalmastery.data.PlayerElementData;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Cópia local, só de leitura para a GUI. Quem manda é o servidor. */
@Mod.EventBusSubscriber(modid = ElementalMastery.MOD_ID, value = Dist.CLIENT)
public final class ClientElementData {
    private static final PlayerElementData DATA = new PlayerElementData();

    private ClientElementData() {}

    public static PlayerElementData get() {
        return DATA;
    }

    public static void update(CompoundTag tag) {
        DATA.load(tag);
    }

    /** Evita mostrar dados de um mundo ao entrar noutro. */
    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        DATA.load(new CompoundTag());
    }
}
