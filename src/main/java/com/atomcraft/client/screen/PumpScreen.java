package com.atomcraft.client.screen;

import com.atomcraft.fluid.PumpBlockEntity;
import com.atomcraft.menu.PumpMenu;
import com.atomcraft.network.MachineTogglePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

/** Bomba: energia à esquerda, o fluido guardado no meio, o progresso à direita e o botão "remover fontes". */
public class PumpScreen extends MachineScreen<PumpMenu> {

    private static final int TANK_X = 30, TANK_Y = 21, TANK_W = 40, TANK_H = 46;
    private static final int CLEAR_X = 80, CLEAR_Y = 56, CLEAR_W = 72, CLEAR_H = 12;

    public PumpScreen(PumpMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, PumpMenu.WIDTH, PumpMenu.HEIGHT);
    }

    @Override
    protected void extractPanels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        TechGui.glass(graphics, leftPos + TANK_X - 3, topPos + TANK_Y - 3, TANK_W + 6, TANK_H + 6);
        TechGui.glass(graphics, leftPos + 78, topPos + 18, 76, 52);
    }

    @Override
    protected void extractMachine(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        float energy = menu.capacity() <= 0 ? 0 : (float) menu.energy() / menu.capacity();
        TechGui.verticalBar(graphics, leftPos + 9, topPos + 21, 11, 46, energy, TechGui.ENERGY);
        FluidGauge.vertical(graphics, leftPos + TANK_X, topPos + TANK_Y, TANK_W, TANK_H, menu.fluid(), menu.amount(), PumpBlockEntity.CAPACITY);
        TechGui.verticalBar(graphics, leftPos + 158, topPos + 21, 11, 46, menu.progress(), TechGui.PROGRESS);

        int x = leftPos + 82, y = topPos + 21;
        TechGui.smallText(graphics, font, Component.translatable("gui.atomcraft.fluid_label").getString(), x, y, TechGui.TEXT_DIM, false);
        Component name = menu.fluid() == Fluids.EMPTY || menu.amount() <= 0 ? Component.translatable("gui.atomcraft.fluid_empty")
                : new FluidStack(menu.fluid(), menu.amount()).getHoverName();
        graphics.text(font, font.plainSubstrByWidth(name.getString(), 70), x, y + 7, TechGui.TEXT_LIGHT, false);
        graphics.text(font, GuiUtil.formatAmount(menu.amount()) + " mB", x, y + 16, TechGui.TEXT_LIGHT, false);
        Component status = menu.infiniteSource() && menu.status() == com.atomcraft.block.entity.MachineStatus.WORKING
                ? Component.translatable("gui.atomcraft.pump_infinite") : menu.status().label();
        graphics.text(font, font.plainSubstrByWidth(status.getString(), 70), x, y + 25, statusColor(menu.status()), false);

        boolean hover = hovering(mouseX, mouseY, CLEAR_X, CLEAR_Y, CLEAR_W, CLEAR_H);
        int bx = leftPos + CLEAR_X, by = topPos + CLEAR_Y;
        TechGui.button(graphics, font, bx, by, CLEAR_W, CLEAR_H, Component.translatable("gui.atomcraft.pump_clear").getString(), hover, true);
        // Luz do botão: verde = removendo fontes
        graphics.fill(bx + 3, by + 4, bx + 7, by + 8, menu.clearSources() ? TechGui.TEXT_GOOD : 0xFF4A2020);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0 && hovering((int) event.x(), (int) event.y(), CLEAR_X, CLEAR_Y, CLEAR_W, CLEAR_H)) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
            ClientPacketDistributor.sendToServer(new MachineTogglePayload(menu.pos(), MachineTogglePayload.PUMP_CLEAR));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    protected void extractTooltips(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (hovering(mouseX, mouseY, 9, 21, 11, 46)) {
            tooltip(graphics, mouseX, mouseY, energyTooltip(menu.energy(), menu.capacity()));
        } else if (hovering(mouseX, mouseY, TANK_X, TANK_Y, TANK_W, TANK_H)) {
            tooltip(graphics, mouseX, mouseY, FluidGauge.tooltip(menu.fluid(), menu.amount(), PumpBlockEntity.CAPACITY).toArray(Component[]::new));
        } else if (hovering(mouseX, mouseY, 158, 21, 11, 46)) {
            tooltip(graphics, mouseX, mouseY, menu.status().label(), Component.literal(Math.round(menu.progress() * 100) + "%"));
        } else if (hovering(mouseX, mouseY, CLEAR_X, CLEAR_Y, CLEAR_W, CLEAR_H)) {
            tooltip(graphics, mouseX, mouseY,
                    Component.translatable(menu.clearSources() ? "gui.atomcraft.pump_clear_on" : "gui.atomcraft.pump_clear_off"),
                    Component.translatable("gui.atomcraft.pump_clear_hint").withStyle(net.minecraft.ChatFormatting.GRAY));
        }
    }
}
