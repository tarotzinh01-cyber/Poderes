package com.elementalmastery.capability;

import com.elementalmastery.ElementalMastery;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ElementalMastery.MOD_ID)
public final class CapabilityEvents {
    private CapabilityEvents() {}

    @SubscribeEvent
    public static void onAttach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            PlayerElementProvider provider = new PlayerElementProvider();
            event.addCapability(ElementalMastery.id("element_data"), provider);
            event.addListener(provider::invalidate);
        }
    }

    /** Morte e regresso do End criam uma entidade nova: copiar os dados. */
    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        Player original = event.getOriginal();
        original.reviveCaps();
        ElementDataHelper.get(original).ifPresent(oldData ->
                ElementDataHelper.get(event.getEntity()).ifPresent(newData -> newData.copyFrom(oldData)));
        original.invalidateCaps();
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        sync(event.getEntity());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        sync(event.getEntity());
    }

    @SubscribeEvent
    public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        sync(event.getEntity());
    }

    private static void sync(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            ElementDataHelper.sync(serverPlayer);
        }
    }
}
