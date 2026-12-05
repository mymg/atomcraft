package com.atomcraft.client.screen;

import com.atomcraft.network.MachineTogglePayload;
import com.atomcraft.restoration.RestorationPodBlockEntity;
import com.atomcraft.restoration.RestorationPodMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * Cápsula de Restauração: energia à esquerda; no painel, quem está vinculado (botão para se vincular) e os
 * requisitos do backup (energia para uma restauração, elementos do corpo na rede, Transmissor Sem Fio na rede).
 */
public class RestorationPodScreen extends MachineScreen<RestorationPodMenu> {

    private static final int BAR_X = 9, BAR_Y = 21, BAR_W = 14, BAR_H = 80;
    private static final int PANEL_X = 29, PANEL_Y = 21, PANEL_W = 139, PANEL_H = 80;
    private static final int LINK_X = 112, LINK_Y = 33, LINK_W = 52, LINK_H = 13;

    public RestorationPodScreen(RestorationPodMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, RestorationPodMenu.WIDTH, RestorationPodMenu.HEIGHT);
    }

    @Override
    protected boolean showsInventory() {
        return false;
    }

    @Override
    protected void extractPanels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        TechGui.glass(graphics, leftPos + PANEL_X, topPos + PANEL_Y, PANEL_W, PANEL_H);
    }

    @Override
    protected void extractMachine(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        float fraction = menu.capacity() <= 0 ? 0 : (float) menu.energy() / menu.capacity();
        TechGui.verticalBar(graphics, leftPos + BAR_X, topPos + BAR_Y, BAR_W, BAR_H, fraction, TechGui.ENERGY);
        // Marca da energia de uma restauração
        if (menu.capacity() > 0) {
            int markY = topPos + BAR_Y + BAR_H - Math.round(BAR_H * Math.min(1f, (float) menu.cost() / menu.capacity()));
            graphics.fill(leftPos + BAR_X - 2, markY, leftPos + BAR_X + BAR_W + 2, markY + 1, 0xFFFFC040);
        }

        int x = leftPos + PANEL_X + 4, y = topPos + PANEL_Y + 4;
        TechGui.smallText(graphics, font, Component.translatable("gui.atomcraft.pod_linked").getString(), x, y, TechGui.TEXT_DIM, false);
        String name = menu.flag(RestorationPodBlockEntity.FLAG_LINKED) && !menu.ownerName().isEmpty() ? menu.ownerName()
                : Component.translatable("gui.atomcraft.pod_nobody").getString();
        graphics.text(font, font.plainSubstrByWidth(name, 76), x, y + 9, TechGui.TEXT_LIGHT, false);
        TechGui.button(graphics, font, leftPos + LINK_X, topPos + LINK_Y, LINK_W, LINK_H,
                Component.translatable("gui.atomcraft.pod_link").getString(), hovering(mouseX, mouseY, LINK_X, LINK_Y, LINK_W, LINK_H), true);

        int ry = y + 28;
        requirement(graphics, x, ry, menu.energy() >= menu.cost(),
                Component.translatable("gui.atomcraft.pod_req_energy", GuiUtil.formatAmount(menu.cost())));
        requirement(graphics, x, ry + 11, menu.flag(RestorationPodBlockEntity.FLAG_ELEMENTS),
                Component.translatable("gui.atomcraft.pod_req_elements"));
        requirement(graphics, x, ry + 22, menu.flag(RestorationPodBlockEntity.FLAG_TRANSMITTER),
                Component.translatable("gui.atomcraft.pod_req_transmitter"));
        if (menu.flag(RestorationPodBlockEntity.FLAG_BACKUP)) {
            TechGui.smallText(graphics, font, Component.translatable("gui.atomcraft.pod_holding").getString(), x, ry + 34, 0xFFFFC040, false);
        }

        graphics.text(font, font.plainSubstrByWidth(menu.status().label().getString(), 160), leftPos + 9, topPos + 108,
                statusColor(menu.status()), false);
    }

    private void requirement(GuiGraphicsExtractor graphics, int x, int y, boolean ok, Component text) {
        graphics.text(font, ok ? "✔" : "✘", x, y, ok ? TechGui.TEXT_GOOD : TechGui.TEXT_BAD, false);
        graphics.text(font, font.plainSubstrByWidth(text.getString(), 118), x + 10, y, ok ? TechGui.TEXT_LIGHT : TechGui.TEXT_DIM, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0 && hovering((int) event.x(), (int) event.y(), LINK_X, LINK_Y, LINK_W, LINK_H)) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
            ClientPacketDistributor.sendToServer(new MachineTogglePayload(menu.pos(), MachineTogglePayload.POD_LINK));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    protected void extractTooltips(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (hovering(mouseX, mouseY, BAR_X, BAR_Y, BAR_W, BAR_H)) {
            tooltip(graphics, mouseX, mouseY, energyTooltip(menu.energy(), menu.capacity()));
        } else if (hovering(mouseX, mouseY, LINK_X, LINK_Y, LINK_W, LINK_H)) {
            tooltip(graphics, mouseX, mouseY, Component.translatable("gui.atomcraft.pod_link_hint"));
        } else if (hovering(mouseX, mouseY, PANEL_X, PANEL_Y + 54, PANEL_W, 11)) {
            tooltip(graphics, mouseX, mouseY, Component.translatable("gui.atomcraft.pod_req_transmitter"),
                    Component.translatable("gui.atomcraft.pod_req_transmitter_hint").withColor(TechGui.TEXT_DIM));
        } else if (hovering(mouseX, mouseY, PANEL_X, PANEL_Y + 43, PANEL_W, 11)) {
            tooltip(graphics, mouseX, mouseY, Component.translatable("gui.atomcraft.pod_req_elements"),
                    Component.literal(com.atomcraft.client.ClientState.formula(RestorationPodBlockEntity.bodyCost())).withColor(TechGui.TEXT_TEAL),
                    Component.translatable("gui.atomcraft.pod_req_hint").withColor(TechGui.TEXT_DIM));
        }
    }
}
