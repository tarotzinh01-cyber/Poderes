package com.elementalmastery.ability;

import com.elementalmastery.ElementalMastery;
import com.elementalmastery.data.Element;
import com.elementalmastery.data.PlayerElementData;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

import java.util.Locale;

/** Três poderes por elemento. tier 0, 1 e 2 correspondem às teclas R, V e G. */
public enum Ability {
    FROST_BURST(Element.ICE, 0, 5),
    ICE_LANCE(Element.ICE, 1, 8),
    BLIZZARD(Element.ICE, 2, 30),
    FIREBALL(Element.FIRE, 0, 3),
    FLAME_WAVE(Element.FIRE, 1, 10),
    ERUPTION(Element.FIRE, 2, 30),
    LIGHTNING_STRIKE(Element.LIGHTNING, 0, 6),
    THUNDER_DASH(Element.LIGHTNING, 1, 8),
    STORM(Element.LIGHTNING, 2, 35),
    HEAL(Element.NATURE, 0, 15),
    ROOTS(Element.NATURE, 1, 12),
    BLESSING(Element.NATURE, 2, 45),
    BLINK(Element.VOID, 0, 4),
    VOID_PULL(Element.VOID, 1, 12),
    COLLAPSE(Element.VOID, 2, 35);

    private static final int[] KILLS = {10, 30, 60};

    private final Element element;
    private final int tier;
    private final int cooldownSeconds;

    Ability(Element element, int tier, int cooldownSeconds) {
        this.element = element;
        this.tier = tier;
        this.cooldownSeconds = cooldownSeconds;
    }

    public Element element() {
        return element;
    }

    public int tier() {
        return tier;
    }

    public int requiredKills() {
        return KILLS[tier];
    }

    public int cooldownTicks() {
        return cooldownSeconds * 20;
    }

    public ResourceLocation id() {
        return ElementalMastery.id(name().toLowerCase(Locale.ROOT));
    }

    public MutableComponent displayName() {
        return Component.translatable("ability.elementalmastery." + id().getPath());
    }

    public MutableComponent description() {
        return Component.translatable("ability.elementalmastery." + id().getPath() + ".desc");
    }

    public boolean canUnlock(PlayerElementData data) {
        if (data.getElement() != element || data.isUnlocked(id()) || data.getKills() < requiredKills()) {
            return false;
        }
        return tier == 0 || data.isUnlocked(of(element, tier - 1).id());
    }

    /** @return null se o elemento for NONE ou o tier não existir */
    public static Ability of(Element element, int tier) {
        for (Ability ability : values()) {
            if (ability.element == element && ability.tier == tier) {
                return ability;
            }
        }
        return null;
    }
}
