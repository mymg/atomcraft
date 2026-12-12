package com.atomcraft.client.screen;

import com.atomcraft.network.TeleporterActionPayload;
import com.atomcraft.network.TeleporterListPayload;
import com.atomcraft.teleport.TeleporterBlockEntity;
import com.atomcraft.teleport.TeleporterMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.UUID;

/**
 * Teleporter: em cima, o nome deste Teleporter (Salvar) e se ele é público; no meio, os destinos (os seus e os
 * públicos) com o custo de cada um; embaixo, o botão Teleportar e a energia.
 */
public class TeleporterScreen extends MachineScreen<TeleporterMenu> {

    private static final int NAME_Y = 20, SAVE_X = 131, SAVE_W = 40, PUBLIC_X = 175, PUBLIC_W = 56;
    private static final int LIST_X = 8, LIST_Y = 38, LIST_W = 224, ROW_H = 16, ROWS = 8;
    private static final int GO_X = 164, GO_Y = 174, GO_W = 68, BAR_Y = 194;

    private EditBox nameBox;
    private String lastServerName = "";
    private @Nullable UUID selected;
    private int scroll;

    public TeleporterScreen(TeleporterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, TeleporterMenu.WIDTH, TeleporterMenu.HEIGHT);
    }

    @Override
    protected boolean showsInventory() {
        return false;
    }

    @Override
    protected void init() {
        super.init();
        nameBox = new EditBox(font, leftPos + 9, topPos + NAME_Y, 118, 14, Component.translatable("gui.atomcraft.teleporter_name"));
        nameBox.setMaxLength(TeleporterBlockEntity.MAX_NAME);
        nameBox.setValue(menu.list().name());
        lastServerName = menu.list().name();
        addRenderableWidget(nameBox);
    }

    /** Vitrine do CI: escolhe o primeiro destino. */
    public void showcaseSelectFirst() {
        if (!menu.list().destinations().isEmpty()) selected = menu.list().destinations().getFirst().id();
    }

    @Override
    protected void extractPanels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        TechGui.glass(graphics, leftPos + LIST_X, topPos + LIST_Y, LIST_W, ROWS * ROW_H + 4);
    }

    private static String dimensionName(Identifier dimension) {
        return switch (dimension.toString()) {
            case "minecraft:overworld" -> Component.translatable("gui.atomcraft.dim_overworld").getString();
            case "minecraft:the_nether" -> Component.translatable("gui.atomcraft.dim_nether").getString();
            case "minecraft:the_end" -> Component.translatable("gui.atomcraft.dim_end").getString();
            default -> dimension.getPath();
        };
    }

    private @Nullable TeleporterListPayload.Destination selectedDestination() {
        if (selected == null) return null;
        for (var d : menu.list().destinations()) if (d.id().equals(selected)) return d;
        return null;
    }

    private boolean canTeleport(TeleporterListPayload.Destination d) {
        return menu.energy() >= d.energy();
    }

    @Override
    protected void extractMachine(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        // O servidor mudou o nome (ex.: outro jogador): atualiza a caixa se o jogador não estiver editando
        String serverName = menu.list().name();
        if (!serverName.equals(lastServerName)) {
            if (!nameBox.isFocused()) nameBox.setValue(serverName);
            lastServerName = serverName;
        }
        boolean nameChanged = !nameBox.getValue().strip().isEmpty() && !nameBox.getValue().strip().equals(serverName);
        TechGui.button(graphics, font, leftPos + SAVE_X, topPos + NAME_Y, SAVE_W, 14, Component.translatable("gui.atomcraft.save").getString(),
                hovering(mouseX, mouseY, SAVE_X, NAME_Y, SAVE_W, 14), nameChanged);
        TechGui.button(graphics, font, leftPos + PUBLIC_X, topPos + NAME_Y, PUBLIC_W, 14,
                Component.translatable(menu.list().isPublic() ? "gui.atomcraft.teleporter_public" : "gui.atomcraft.teleporter_private").getString(),
                hovering(mouseX, mouseY, PUBLIC_X, NAME_Y, PUBLIC_W, 14), menu.list().isPublic());

        List<TeleporterListPayload.Destination> list = menu.list().destinations();
        scroll = Math.max(0, Math.min(scroll, Math.max(0, list.size() - ROWS)));
        if (list.isEmpty()) {
            graphics.text(font, Component.translatable("gui.atomcraft.teleporter_none"), leftPos + LIST_X + 5, topPos + LIST_Y + 6, TechGui.TEXT_DIM, false);
        }
        for (int row = 0; row < ROWS && scroll + row < list.size(); row++) {
            var d = list.get(scroll + row);
            int x = leftPos + LIST_X + 4, y = topPos + LIST_Y + 2 + row * ROW_H;
            boolean isSelected = d.id().equals(selected);
            if (isSelected) graphics.fill(x - 2, y, x + LIST_W - 6, y + ROW_H, 0x602E8F7E);
            else if (hovering(mouseX, mouseY, LIST_X + 2, LIST_Y + 2 + row * ROW_H, LIST_W - 4, ROW_H)) graphics.fill(x - 2, y, x + LIST_W - 6, y + ROW_H, 0x302E8F7E);
            graphics.text(font, font.plainSubstrByWidth(d.name(), 130), x, y + 1, canTeleport(d) ? TechGui.TEXT_LIGHT : TechGui.TEXT_DIM, false);
            String where = dimensionName(d.dimension()) + " · " + d.pos().getX() + ", " + d.pos().getY() + ", " + d.pos().getZ()
                    + (d.isPublic() ? " · " + d.owner() : "");
            TechGui.smallText(graphics, font, font.plainSubstrByWidth(where, 250), x, y + 10, TechGui.TEXT_DIM, false);
            String energyText = GuiUtil.formatAmount(d.energy()) + " FE";
            String heliumText = d.helium() + " He";
            int right = leftPos + LIST_X + LIST_W - 8;
            graphics.text(font, energyText, right - font.width(energyText), y + 1, canTeleport(d) ? TechGui.TEXT_TEAL : TechGui.TEXT_BAD, false);
            TechGui.smallText(graphics, font, heliumText, right - TechGui.smallWidth(font, heliumText), y + 10, 0xFFC8F7FF, false);
        }
        if (list.size() > ROWS) {
            int trackY = topPos + LIST_Y + 2, trackH = ROWS * ROW_H;
            int thumbH = Math.max(10, trackH * ROWS / list.size());
            int thumbY = trackY + (trackH - thumbH) * scroll / (list.size() - ROWS);
            graphics.fill(leftPos + LIST_X + LIST_W - 4, thumbY, leftPos + LIST_X + LIST_W - 2, thumbY + thumbH, TechGui.GLASS_EDGE);
        }

        var dest = selectedDestination();
        Component info = dest == null ? Component.translatable("gui.atomcraft.teleporter_pick")
                : Component.translatable("gui.atomcraft.teleporter_to", dest.name());
        graphics.text(font, font.plainSubstrByWidth(info.getString(), GO_X - 14), leftPos + 9, topPos + GO_Y + 3,
                dest == null ? TechGui.TEXT_DIM : TechGui.TEXT_LIGHT, false);
        TechGui.button(graphics, font, leftPos + GO_X, topPos + GO_Y, GO_W, 14, Component.translatable("gui.atomcraft.teleport").getString(),
                hovering(mouseX, mouseY, GO_X, GO_Y, GO_W, 14), dest != null && canTeleport(dest));

        float fraction = menu.capacity() <= 0 ? 0 : (float) menu.energy() / menu.capacity();
        TechGui.horizontalBar(graphics, leftPos + 9, topPos + BAR_Y, LIST_W - 2, 8, fraction, TechGui.ENERGY);
        graphics.text(font, font.plainSubstrByWidth(menu.status().label().getString(), 120), leftPos + 9, topPos + BAR_Y + 11,
                statusColor(menu.status()), false);
        String stored = GuiUtil.formatAmount(menu.energy()) + " / " + GuiUtil.formatAmount(menu.capacity()) + " FE";
        graphics.text(font, stored, leftPos + LIST_X + LIST_W - 2 - font.width(stored), topPos + BAR_Y + 11, TechGui.TEXT_DIM, false);
    }

    private void click() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
    }

    private void send(int action, String text, UUID target) {
        ClientPacketDistributor.sendToServer(new TeleporterActionPayload(menu.pos(), action, text, target));
    }

    private void saveName() {
        String value = nameBox.getValue().strip();
        if (value.isEmpty() || value.equals(menu.list().name())) return;
        send(TeleporterActionPayload.RENAME, value, TeleporterActionPayload.NONE);
        nameBox.setFocused(false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            int mx = (int) event.x(), my = (int) event.y();
            if (hovering(mx, my, SAVE_X, NAME_Y, SAVE_W, 14)) {
                click();
                saveName();
                return true;
            }
            if (hovering(mx, my, PUBLIC_X, NAME_Y, PUBLIC_W, 14)) {
                click();
                send(TeleporterActionPayload.TOGGLE_PUBLIC, "", TeleporterActionPayload.NONE);
                return true;
            }
            var dest = selectedDestination();
            if (dest != null && hovering(mx, my, GO_X, GO_Y, GO_W, 14) && canTeleport(dest)) {
                click();
                send(TeleporterActionPayload.TELEPORT, "", dest.id());
                return true;
            }
            List<TeleporterListPayload.Destination> list = menu.list().destinations();
            for (int row = 0; row < ROWS && scroll + row < list.size(); row++) {
                if (hovering(mx, my, LIST_X + 2, LIST_Y + 2 + row * ROW_H, LIST_W - 4, ROW_H)) {
                    click();
                    UUID id = list.get(scroll + row).id();
                    if (doubleClick && id.equals(selected) && canTeleport(list.get(scroll + row))) send(TeleporterActionPayload.TELEPORT, "", id);
                    selected = id;
                    nameBox.setFocused(false);
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (hovering((int) mouseX, (int) mouseY, LIST_X, LIST_Y, LIST_W, ROWS * ROW_H + 4)) {
            scroll = Math.max(0, Math.min(Math.max(0, menu.list().destinations().size() - ROWS), scroll - (int) Math.signum(scrollY)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (nameBox.isFocused()) {
            if (event.key() == GLFW.GLFW_KEY_ENTER || event.key() == GLFW.GLFW_KEY_KP_ENTER) {
                saveName();
                return true;
            }
            if (event.key() != GLFW.GLFW_KEY_ESCAPE) {
                nameBox.keyPressed(event);
                return true;
            }
        }
        return super.keyPressed(event);
    }

    @Override
    protected void extractTooltips(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (hovering(mouseX, mouseY, PUBLIC_X, NAME_Y, PUBLIC_W, 14)) {
            tooltip(graphics, mouseX, mouseY, Component.translatable("gui.atomcraft.teleporter_public_hint"));
            return;
        }
        List<TeleporterListPayload.Destination> list = menu.list().destinations();
        for (int row = 0; row < ROWS && scroll + row < list.size(); row++) {
            if (!hovering(mouseX, mouseY, LIST_X + 2, LIST_Y + 2 + row * ROW_H, LIST_W - 4, ROW_H)) continue;
            var d = list.get(scroll + row);
            tooltip(graphics, mouseX, mouseY, Component.literal(d.name()),
                    Component.translatable("gui.atomcraft.teleporter_owner", d.owner()).withColor(TechGui.TEXT_DIM),
                    Component.translatable("gui.atomcraft.teleporter_cost", String.format("%,d", d.energy()), d.helium()).withColor(TechGui.TEXT_TEAL),
                    Component.translatable("gui.atomcraft.teleporter_double_click").withColor(TechGui.TEXT_DIM));
            return;
        }
        if (hovering(mouseX, mouseY, 9, BAR_Y, LIST_W - 2, 8)) tooltip(graphics, mouseX, mouseY, energyTooltip(menu.energy(), menu.capacity()));
    }
}
