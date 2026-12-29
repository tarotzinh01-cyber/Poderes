package com.elementalmastery.ability;

import com.elementalmastery.ElementalMastery;
import com.elementalmastery.capability.ElementDataHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Valida no servidor tudo o que o cliente pede. */
@Mod.EventBusSubscriber(modid = ElementalMastery.MOD_ID)
public final class AbilityManager {
    private static final Map<UUID, Map<Ability, Integer>> COOLDOWNS = new HashMap<>();

    private AbilityManager() {}

    public static void activate(ServerPlayer player, int slot) {
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }
        ElementDataHelper.get(player).ifPresent(data -> {
            Ability ability = Ability.of(data.getElement(), slot);
            if (ability == null) {
                message(player, Component.translatable("message.elementalmastery.no_element"));
                return;
            }
            if (!data.isUnlocked(ability.id())) {
                message(player, Component.translatable("message.elementalmastery.locked", ability.displayName()));
                return;
            }
            int now = player.server.getTickCount();
            Map<Ability, Integer> cooldowns = COOLDOWNS.computeIfAbsent(player.getUUID(), id -> new HashMap<>());
            int remaining = cooldowns.getOrDefault(ability, 0) - now;
            if (remaining > 0) {
                message(player, Component.translatable("message.elementalmastery.cooldown",
                        ability.displayName(), (remaining + 19) / 20));
                return;
            }
            if (AbilityEffects.cast(player, ability)) {
                cooldowns.put(ability, now + ability.cooldownTicks());
            }
        });
    }

    public static void unlock(ServerPlayer player, Ability ability) {
        ElementDataHelper.get(player).ifPresent(data -> {
            if (!ability.canUnlock(data)) {
                return;
            }
            ElementDataHelper.modify(player, d -> d.unlock(ability.id()));
            message(player, Component.translatable("message.elementalmastery.unlocked", ability.displayName())
                    .withStyle(ChatFormatting.GOLD));
            player.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1, 1);
        });
    }

    private static void message(ServerPlayer player, Component text) {
        player.displayClientMessage(text, true);
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        COOLDOWNS.clear();
    }
}
