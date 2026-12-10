package com.atomcraft.client.screen;

import com.atomcraft.fishing.FishingMachineBlockEntity;
import com.atomcraft.fishing.FishingMachineMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Máquina de Pesca: energia à esquerda, vara e isca, saída 3×3 e espera da fisgada à direita. */
public class FishingMachineScreen extends MachineScreen<FishingMachineMenu> {

    private static final int WAIT = 0xFF4FA8FF;

    public FishingMachineScreen(FishingMachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, FishingMachineMenu.WIDTH, FishingMachineMenu.HEIGHT);
    }

    @Override
    protected void extractPanels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        TechGui.glass(graphics, leftPos + 22, topPos + 21, 133, 60);
    }

    @Override
    protected void extractMachine(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        float energy = menu.capacity() <= 0 ? 0 : (float) menu.energy() / menu.capacity();
        TechGui.verticalBar(graphics, leftPos + 9, topPos + 21, 11, 60, energy, TechGui.ENERGY);
        TechGui.verticalBar(graphics, leftPos + 158, topPos + 21, 11, 60, menu.progress(), WAIT);
        graphics.text(font, Component.translatable("gui.atomcraft.fishing_rod"), leftPos + 52, topPos + 32, TechGui.TEXT_TEAL, false);
        graphics.text(font, Component.translatable("gui.atomcraft.fishing_bait"), leftPos + 52, topPos + 60, TechGui.TEXT_TEAL, false);
        graphics.text(font, font.plainSubstrByWidth(menu.status().label().getString(), 158), leftPos + 9, topPos + 87,
                statusColor(menu.status()), false);
        int water = menu.water();
        Component label = Component.translatable(switch (water) {
            case FishingMachineBlockEntity.WATER_OPEN -> "gui.atomcraft.fishing_open_water";
            case FishingMachineBlockEntity.WATER_SMALL -> "gui.atomcraft.fishing_water";
            default -> "gui.atomcraft.fishing_no_water";
        });
        int color = water == FishingMachineBlockEntity.WATER_OPEN ? TechGui.TEXT_GOOD
                : water == FishingMachineBlockEntity.WATER_SMALL ? TechGui.TEXT_LIGHT : TechGui.TEXT_BAD;
        graphics.text(font, font.plainSubstrByWidth(label.getString(), 158), leftPos + 9, topPos + 98, color, false);
    }

    @Override
    protected void extractTooltips(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (hovering(mouseX, mouseY, 9, 21, 11, 60)) {
            tooltip(graphics, mouseX, mouseY, energyTooltip(menu.energy(), menu.capacity()));
        } else if (hovering(mouseX, mouseY, 158, 21, 11, 60)) {
            tooltip(graphics, mouseX, mouseY, Component.translatable("gui.atomcraft.fishing_wait"),
                    Component.literal(Math.round(menu.progress() * 100) + "%"));
        } else if (hovering(mouseX, mouseY, 9, 96, 160, 11)) {
            tooltip(graphics, mouseX, mouseY, Component.translatable("gui.atomcraft.fishing_water_hint"));
        }
    }
}
