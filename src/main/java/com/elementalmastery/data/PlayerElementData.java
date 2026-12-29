package com.elementalmastery.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/** Dados elementais de um jogador. Não envia pacotes: usa ElementDataHelper.modify no servidor. */
public class PlayerElementData {
    private static final String TAG_ELEMENT = "Element";
    private static final String TAG_KILLS = "Kills";
    private static final String TAG_UNLOCKED = "Unlocked";

    private Element element = Element.NONE;
    private int kills;
    private final Set<ResourceLocation> unlocked = new LinkedHashSet<>();

    public Element getElement() {
        return element;
    }

    public int getKills() {
        return kills;
    }

    public Set<ResourceLocation> getUnlocked() {
        return Collections.unmodifiableSet(unlocked);
    }

    public boolean isUnlocked(ResourceLocation ability) {
        return unlocked.contains(ability);
    }

    public void setElement(Element newElement, boolean resetProgress) {
        if (element == newElement) {
            return;
        }
        element = newElement;
        // Sem elemento não há progresso para guardar.
        if (resetProgress || newElement == Element.NONE) {
            resetProgress();
        }
    }

    public void addKill() {
        if (element != Element.NONE && kills < Integer.MAX_VALUE) {
            kills++;
        }
    }

    /** @return true se a habilidade era nova */
    public boolean unlock(ResourceLocation ability) {
        return unlocked.add(ability);
    }

    public void resetProgress() {
        kills = 0;
        unlocked.clear();
    }

    public void copyFrom(PlayerElementData other) {
        load(other.save());
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString(TAG_ELEMENT, element.getId());
        tag.putInt(TAG_KILLS, kills);
        ListTag list = new ListTag();
        unlocked.forEach(ability -> list.add(StringTag.valueOf(ability.toString())));
        tag.put(TAG_UNLOCKED, list);
        return tag;
    }

    public void load(CompoundTag tag) {
        element = Element.byId(tag.getString(TAG_ELEMENT));
        kills = Math.max(0, tag.getInt(TAG_KILLS));
        unlocked.clear();
        ListTag list = tag.getList(TAG_UNLOCKED, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            ResourceLocation ability = ResourceLocation.tryParse(list.getString(i));
            if (ability != null) {
                unlocked.add(ability);
            }
        }
    }
}
