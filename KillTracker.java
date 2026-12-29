package com.elementalmastery.progression;

import com.elementalmastery.ElementalMastery;
import com.elementalmastery.ability.Ability;
import com.elementalmastery.capability.ElementDataHelper;
import com.elementalmastery.data.Element;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ElementalMastery.MOD_ID)
public final class KillTracker {
    private KillTracker() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Enemy)) {
            return;
        }
        // getKillCredit cobre mortes por fogo depois de o jogador ter atingido o monstro.
        ServerPlayer player = event.getSource().getEntity() instanceof ServerPlayer direct ? direct
                : event.getEntity().getKillCredit() instanceof ServerPlayer credited ? credited : null;
        if (player == null) {
            return;
        }
        ElementDataHelper.get(player).ifPresent(data -> {
            if (data.getElement() == Element.NONE) {
                return;
            }
            ElementDataHelper.modify(player, d -> d.addKill());
            for (int tier = 0; tier < 3; tier++) {
                Ability ability = Ability.of(data.getElement(), tier);
                if (ability != null && data.getKills() == ability.requiredKills()
                        && !data.isUnlocked(ability.id())) {
                    player.displayClientMessage(Component.translatable(
                            "message.elementalmastery.available", ability.displayName())
                            .withStyle(ChatFormatting.GOLD), true);
                    player.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1, 1);
                }
            }
        });
    }
}
