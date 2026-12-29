package com.elementalmastery.client;

import com.elementalmastery.ElementalMastery;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ElementalMastery.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModKeybinds {
    public static final KeyMapping PANEL = key("panel", GLFW.GLFW_KEY_K);
    public static final KeyMapping[] ABILITIES = {
            key("ability1", GLFW.GLFW_KEY_R),
            key("ability2", GLFW.GLFW_KEY_V),
            key("ability3", GLFW.GLFW_KEY_G)
    };

    private ModKeybinds() {}

    private static KeyMapping key(String name, int code) {
        return new KeyMapping("key.elementalmastery." + name, KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM, code, "key.categories.elementalmastery");
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(PANEL);
        for (KeyMapping mapping : ABILITIES) {
            event.register(mapping);
        }
    }
}
