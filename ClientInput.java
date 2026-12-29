package com.elementalmastery.client;

import com.elementalmastery.ElementalMastery;
import com.elementalmastery.client.screen.ElementScreen;
import com.elementalmastery.data.Element;
import com.elementalmastery.network.ActivateAbilityPacket;
import com.elementalmastery.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ElementalMastery.MOD_ID, value = Dist.CLIENT)
public final class ClientInput {
    private ClientInput() {}

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || minecraft.player == null) {
            return;
        }
        while (ModKeybinds.PANEL.consumeClick()) {
            if (ClientElementData.get().getElement() == Element.NONE) {
                minecraft.player.displayClientMessage(
                        Component.translatable("message.elementalmastery.no_element"), true);
            } else {
                minecraft.setScreen(new ElementScreen());
            }
        }
        for (int slot = 0; slot < ModKeybinds.ABILITIES.length; slot++) {
            while (ModKeybinds.ABILITIES[slot].consumeClick()) {
                ModNetwork.sendToServer(new ActivateAbilityPacket(slot));
            }
        }
    }
}
