package com.elementalmastery.client.screen;

import com.elementalmastery.ability.Ability;
import com.elementalmastery.client.ClientElementData;
import com.elementalmastery.client.ModKeybinds;
import com.elementalmastery.data.Element;
import com.elementalmastery.data.PlayerElementData;
import com.elementalmastery.network.ModNetwork;
import com.elementalmastery.network.UnlockAbilityPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public class ElementScreen extends Screen {
    private static final int WIDTH = 240;
    private static final int HEIGHT = 200;
    private static final int NODE = 28;
    private static final int SPACING = 48;

    public ElementScreen() {
        super(Component.translatable("screen.elementalmastery.title"));
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int top() {
        return (height - HEIGHT) / 2;
    }

    private int nodeX() {
        return left() + 30;
    }

    private int nodeY(int tier) {
        return top() + 56 + tier * SPACING;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        PlayerElementData data = ClientElementData.get();
        Element element = data.getElement();
        int left = left();
        int top = top();

        graphics.fill(left, top, left + WIDTH, top + HEIGHT, 0xF0101018);
        graphics.renderOutline(left, top, WIDTH, HEIGHT, 0xFF8070C0);

        graphics.renderItem(new ItemStack(icon(element)), left + 10, top + 8);
        graphics.drawString(font, element.getDisplayName(), left + 32, top + 12, 0xFFFFFF);
        graphics.drawString(font, killsText(data), left + 10, top + 32, 0xCCCCCC);

        List<Component> tooltip = null;
        for (int tier = 0; tier < 3; tier++) {
            Ability ability = Ability.of(element, tier);
            if (ability == null) {
                continue;
            }
            boolean unlocked = data.isUnlocked(ability.id());
            boolean available = ability.canUnlock(data);
            int x = nodeX();
            int y = nodeY(tier);
            int color = unlocked ? 0xFF3FAE5A : available ? 0xFFE0B030 : 0xFF555560;

            if (tier > 0) {
                graphics.fill(x + NODE / 2 - 1, y - (SPACING - NODE), x + NODE / 2 + 1, y, color);
            }
            graphics.fill(x, y, x + NODE, y + NODE, color);
            graphics.fill(x + 3, y + 3, x + NODE - 3, y + NODE - 3, 0xFF20202A);
            graphics.drawCenteredString(font, String.valueOf(tier + 1), x + NODE / 2, y + 10, 0xFFFFFF);

            graphics.drawString(font, ability.displayName(), x + NODE + 10, y + 4, unlocked ? 0xFFFFFF : 0xAAAAAA);
            Component status = unlocked
                    ? Component.translatable("screen.elementalmastery.unlocked",
                    ModKeybinds.ABILITIES[tier].getTranslatedKeyMessage())
                    : available
                    ? Component.translatable("screen.elementalmastery.click")
                    : Component.translatable("screen.elementalmastery.requires", ability.requiredKills());
            graphics.drawString(font, status, x + NODE + 10, y + 17, color);

            if (isOver(mouseX, mouseY, tier)) {
                tooltip = new ArrayList<>();
                tooltip.add(ability.displayName());
                tooltip.add(ability.description());
                tooltip.add(Component.translatable("screen.elementalmastery.cooldown",
                        ability.cooldownTicks() / 20));
            }
        }

        super.render(graphics, mouseX, mouseY, partialTick);
        if (tooltip != null) {
            graphics.renderComponentTooltip(font, tooltip, mouseX, mouseY);
        }
    }

    private Component killsText(PlayerElementData data) {
        for (int tier = 0; tier < 3; tier++) {
            Ability ability = Ability.of(data.getElement(), tier);
            if (ability != null && data.getKills() < ability.requiredKills()) {
                return Component.translatable("screen.elementalmastery.kills_next",
                        data.getKills(), ability.requiredKills());
            }
        }
        return Component.translatable("screen.elementalmastery.kills", data.getKills());
    }

    private boolean isOver(double mouseX, double mouseY, int tier) {
        return mouseX >= nodeX() && mouseX < nodeX() + NODE
                && mouseY >= nodeY(tier) && mouseY < nodeY(tier) + NODE;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            PlayerElementData data = ClientElementData.get();
            for (int tier = 0; tier < 3; tier++) {
                Ability ability = Ability.of(data.getElement(), tier);
                if (ability != null && isOver(mouseX, mouseY, tier) && ability.canUnlock(data)) {
                    ModNetwork.sendToServer(new UnlockAbilityPacket(ability));
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private static Item icon(Element element) {
        return switch (element) {
            case ICE -> Items.BLUE_ICE;
            case FIRE -> Items.BLAZE_POWDER;
            case LIGHTNING -> Items.LIGHTNING_ROD;
            case NATURE -> Items.OAK_SAPLING;
            case VOID -> Items.ENDER_PEARL;
            case NONE -> Items.BARRIER;
        };
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
