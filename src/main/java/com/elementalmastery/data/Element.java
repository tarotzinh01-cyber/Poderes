package com.elementalmastery.data;

import com.elementalmastery.ElementalMastery;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Os elementos possíveis. O "id" é o que fica gravado em NBT: não o mudes depois de lançar o mod. */
public enum Element {
    NONE("none", "nenhum", ChatFormatting.GRAY),
    ICE("ice", "gelo", ChatFormatting.AQUA),
    FIRE("fire", "fogo", ChatFormatting.RED),
    LIGHTNING("lightning", "raio", ChatFormatting.YELLOW),
    NATURE("nature", "natureza", ChatFormatting.GREEN),
    VOID("void", "void", ChatFormatting.DARK_PURPLE);

    private final String id;
    private final String commandName;
    private final ChatFormatting color;

    Element(String id, String commandName, ChatFormatting color) {
        this.id = id;
        this.commandName = commandName;
        this.color = color;
    }

    public String getId() {
        return id;
    }

    public String getCommandName() {
        return commandName;
    }

    public ChatFormatting getColor() {
        return color;
    }

    public MutableComponent getDisplayName() {
        return Component.translatable("element." + ElementalMastery.MOD_ID + "." + id).withStyle(color);
    }

    /** Valores desconhecidos (save antigo ou corrompido) voltam a NONE. */
    public static Element byId(String id) {
        for (Element element : values()) {
            if (element.id.equals(id)) {
                return element;
            }
        }
        return NONE;
    }
}
