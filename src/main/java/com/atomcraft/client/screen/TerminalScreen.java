package com.atomcraft.client.screen;

import com.atomcraft.chemistry.ChemicalElement;
import com.atomcraft.chemistry.Composition;
import com.atomcraft.client.ClientState;
import com.atomcraft.block.entity.MachineBlockEntity;
import com.atomcraft.block.entity.MachineStatus;
import com.atomcraft.menu.TerminalMenu;
import com.atomcraft.network.TerminalActionPayload;
import com.atomcraft.network.TerminalDataPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Terminal de Elementos, com duas abas:
 * <ul>
 * <li>Elementos: o estoque da rede como uma tabela periódica (sem estoque fica apagado). Clique num
 * elemento para definir a reserva mínima dele: as máquinas não usam o que estiver abaixo da reserva.</li>
 * <li>Máquinas: as máquinas conectadas à rede, com status e prioridade (maior pega os elementos que faltam
 * primeiro).</li>
 * </ul>
 */
public class TerminalScreen extends MachineScreen<TerminalMenu> {

    /** Grupos da tabela que o mod usa, na ordem das colunas. */
    private static final int[] GROUPS = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18};
    /** Períodos que o mod usa, na ordem das linhas. */
    private static final int[] PERIODS = {1, 2, 3, 4, 5, 6, 7};
    public static final int CELL_W = 20, CELL_H = 24, TABLE_X = 12, TABLE_Y = 22, STORAGE_Y = 224;
    /** Linha logo abaixo da tabela (editor de reserva; na partição de discos, o limite). */
    public static final int BOTTOM_ROW_Y = 196;
    private static final int EDITOR_Y = BOTTOM_ROW_Y, MODE_X = 9, MODE_W = 66, MODE_H = 14, STORAGE_X = 150;
    private static final long[] STEPS = {-1000, -100, -10, 10, 100, 1000};
    private static final int STEP_W = 24, STEP_GAP = 2;
    private static final int LIST_Y = 36, ROW_H = 18, ROWS = 10;
    private static final int COL_NAME = 34, COL_POS = 170, COL_STATUS = 246, COL_PRIORITY = 312;

    private boolean machinesMode;
    private @Nullable ChemicalElement selected;
    private int scroll;
    /** Os exóticos ocupam o espaço vazio do 1º período, entre H e He, como uma legenda. */
    private static final int EXOTIC_COLUMN = 4;

    public TerminalScreen(TerminalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, TerminalMenu.WIDTH, TerminalMenu.HEIGHT);
    }

    @Override
    protected boolean showsInventory() {
        return false;
    }

    /** Posição da célula do elemento, relativa ao painel de 384 de largura (também usada na partição de discos). */
    public static int[] cell(ChemicalElement element) {
        if (element.exotic()) {
            int index = element.ordinal() - ChemicalElement.REDSTONIUM.ordinal();
            return new int[]{TABLE_X + (EXOTIC_COLUMN + index) * CELL_W, TABLE_Y};
        }
        int column = indexOf(GROUPS, group(element));
        int row = indexOf(PERIODS, period(element));
        return new int[]{TABLE_X + column * CELL_W, TABLE_Y + row * CELL_H};
    }

    private static int indexOf(int[] array, int value) {
        for (int i = 0; i < array.length; i++) if (array[i] == value) return i;
        return 0;
    }

    private static int period(ChemicalElement element) {
        int z = element.atomicNumber();
        if (z <= 2) return 1;
        if (z <= 10) return 2;
        if (z <= 18) return 3;
        if (z <= 36) return 4;
        if (z <= 54) return 5;
        if (z <= 86) return 6;
        return 7;
    }

    private static int group(ChemicalElement element) {
        int z = element.atomicNumber();
        if (z == 1) return 1;
        if (z == 2) return 18;
        if (z <= 18) {
            int position = (z - 2) % 8 == 0 ? 8 : (z - 2) % 8;
            return position <= 2 ? position : position + 10;
        }
        if (z <= 36) return z - 18;
        if (z <= 54) return z - 36;
        if (z >= 72 && z <= 86) return z - 68; // 6º período, depois dos lantanídeos
        return 3; // lantanídeos/actinídeos (urânio) ficam na coluna do grupo 3
    }

    /** Vitrine do CI: mostra a aba de máquinas. */
    public void showcaseMachines() {
        machinesMode = true;
    }

    /** Vitrine do CI: escolhe um elemento no editor de reserva. */
    public void showcaseSelect(ChemicalElement element) {
        selected = element;
    }

    @Override
    protected void extractPanels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (machinesMode) {
            TechGui.glass(graphics, leftPos + 8, topPos + 18, imageWidth - 16, EDITOR_Y + 22 - 18);
            return;
        }
        TechGui.glass(graphics, leftPos + 8, topPos + 18, imageWidth - 16, TABLE_Y + PERIODS.length * CELL_H - 16);
        // Moldura discreta em volta da linha de exóticos.
        int count = (int) java.util.Arrays.stream(ChemicalElement.values()).filter(ChemicalElement::exotic).count();
        int x0 = leftPos + TABLE_X + EXOTIC_COLUMN * CELL_W - 2, x1 = x0 + count * CELL_W + 2;
        int y0 = topPos + TABLE_Y - 3, y1 = y0 + CELL_H + 1;
        graphics.fill(x0, y0, x1, y0 + 1, TechGui.GLASS_EDGE_DIM);
        graphics.fill(x0, y1, x1, y1 + 1, TechGui.GLASS_EDGE_DIM);
        graphics.fill(x0, y0, x0 + 1, y1, TechGui.GLASS_EDGE_DIM);
        graphics.fill(x1 - 1, y0, x1, y1, TechGui.GLASS_EDGE_DIM);
    }

    @Override
    protected void extractMachine(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        // Abas (embaixo, à esquerda) e armazenamento
        modeButton(graphics, mouseX, mouseY, 0, "gui.atomcraft.terminal_elements", !machinesMode);
        modeButton(graphics, mouseX, mouseY, 1, "gui.atomcraft.terminal_machines", machinesMode);
        storageRow(graphics, STORAGE_X, STORAGE_Y, imageWidth - 9);
        if (machinesMode) {
            extractMachines(graphics, mouseX, mouseY);
            return;
        }
        Composition totals = ClientState.networkTotals();
        Composition reserves = menu.reserves();
        Component exotic = Component.translatable("gui.atomcraft.exotic");
        graphics.text(font, exotic, leftPos + TABLE_X + EXOTIC_COLUMN * CELL_W - 5 - font.width(exotic), topPos + TABLE_Y + 4,
                TechGui.TEXT_DIM, false);
        for (ChemicalElement element : ChemicalElement.values()) {
            int[] pos = cell(element);
            long amount = totals.get(element);
            int x = leftPos + pos[0], y = topPos + pos[1];
            if (hovering(mouseX, mouseY, pos[0], pos[1], CELL_W, CELL_H - 1)) {
                graphics.fill(x, y - 1, x + CELL_W, y + CELL_H - 2, 0x402E8F7E);
            }
            if (element == selected) graphics.fill(x, y - 1, x + CELL_W, y + CELL_H - 2, 0x602E8F7E);
            TechGui.badge(graphics, font, x + (CELL_W - 16) / 2, y, element, amount <= 0);
            if (reserves.get(element) > 0) {
                // Marca de reserva: canto laranja (vermelho se o estoque está abaixo dela)
                int color = amount < reserves.get(element) ? TechGui.TEXT_BAD : 0xFFFFB040;
                graphics.fill(x + CELL_W - 5, y - 1, x + CELL_W - 1, y, color);
                graphics.fill(x + CELL_W - 2, y - 1, x + CELL_W - 1, y + 3, color);
            }
            if (amount > 0) {
                String text = TechGui.shortAmount(amount);
                TechGui.smallText(graphics, font, text, x + (CELL_W - TechGui.smallWidth(font, text)) / 2, y + 18, TechGui.TEXT_TEAL, false);
            }
        }
        long kinds = totals.elements().values().stream().filter(v -> v > 0).count();
        graphics.text(font, Component.translatable("gui.atomcraft.element_kinds", kinds), leftPos + STORAGE_X, topPos + STORAGE_Y + 11,
                TechGui.TEXT_DIM, false);
        extractEditor(graphics, mouseX, mouseY, totals, reserves);
    }

    private void modeButton(GuiGraphicsExtractor graphics, int mouseX, int mouseY, int index, String key, boolean active) {
        int x = MODE_X + index * (MODE_W + 2);
        boolean hover = hovering(mouseX, mouseY, x, STORAGE_Y, MODE_W, MODE_H);
        if (active) graphics.fill(leftPos + x - 1, topPos + STORAGE_Y - 1, leftPos + x + MODE_W + 1, topPos + STORAGE_Y + MODE_H + 1, TechGui.GLASS_EDGE);
        TechGui.button(graphics, font, leftPos + x, topPos + STORAGE_Y, MODE_W, MODE_H, Component.translatable(key).getString(), hover, true);
    }

    private int stepX(int index) {
        return imageWidth - 9 - (STEPS.length + 1) * (STEP_W + STEP_GAP) + STEP_GAP + index * (STEP_W + STEP_GAP);
    }

    private static String stepLabel(long step) {
        String number = Math.abs(step) >= 1000 ? Math.abs(step) / 1000 + "k" : Long.toString(Math.abs(step));
        return (step < 0 ? "-" : "+") + number;
    }

    /** Linha de baixo da tabela: reserva mínima do elemento escolhido. */
    private void extractEditor(GuiGraphicsExtractor graphics, int mouseX, int mouseY, Composition totals, Composition reserves) {
        int y = topPos + EDITOR_Y;
        if (selected == null) {
            graphics.text(font, Component.translatable("gui.atomcraft.reserve_hint"), leftPos + 9, y + 6, TechGui.TEXT_DIM, false);
            return;
        }
        TechGui.badge(graphics, font, leftPos + 9, y + 2, selected);
        graphics.text(font, TechGui.elementName(selected), leftPos + 30, y, TechGui.TEXT_LIGHT, false);
        long reserve = reserves.get(selected);
        String line = Component.translatable("gui.atomcraft.reserve_value", GuiUtil.formatAmount(reserve),
                GuiUtil.formatAmount(totals.get(selected))).getString();
        graphics.text(font, font.plainSubstrByWidth(line, stepX(0) - 34), leftPos + 30, y + 11, reserve > 0 ? 0xFFFFB040 : TechGui.TEXT_DIM, false);
        for (int i = 0; i <= STEPS.length; i++) {
            int x = stepX(i);
            String label = i < STEPS.length ? stepLabel(STEPS[i]) : Component.translatable("gui.atomcraft.reserve_clear").getString();
            TechGui.button(graphics, font, leftPos + x, y + 3, STEP_W, 14, label, hovering(mouseX, mouseY, x, EDITOR_Y + 3, STEP_W, 14), true);
        }
    }

    private void extractMachines(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        List<TerminalDataPayload.Entry> machines = menu.machines();
        scroll = Math.max(0, Math.min(scroll, Math.max(0, machines.size() - ROWS)));
        int top = topPos + 22;
        graphics.text(font, Component.translatable("gui.atomcraft.terminal_connected", machines.size()), leftPos + 14, top, TechGui.TEXT_TEAL, false);
        graphics.text(font, Component.translatable("gui.atomcraft.terminal_col_pos"), leftPos + COL_POS, top, TechGui.TEXT_DIM, false);
        graphics.text(font, Component.translatable("gui.atomcraft.terminal_col_status"), leftPos + COL_STATUS, top, TechGui.TEXT_DIM, false);
        graphics.text(font, Component.translatable("gui.atomcraft.terminal_col_priority"), leftPos + COL_PRIORITY, top, TechGui.TEXT_DIM, false);
        graphics.fill(leftPos + 12, topPos + LIST_Y - 3, leftPos + imageWidth - 12, topPos + LIST_Y - 2, TechGui.GLASS_EDGE_DIM);
        if (machines.isEmpty()) {
            graphics.text(font, Component.translatable("gui.atomcraft.terminal_no_machines"), leftPos + 14, topPos + LIST_Y + 4, TechGui.TEXT_DIM, false);
            return;
        }
        MachineStatus[] statuses = MachineStatus.values();
        for (int row = 0; row < ROWS && scroll + row < machines.size(); row++) {
            TerminalDataPayload.Entry entry = machines.get(scroll + row);
            int y = topPos + LIST_Y + row * ROW_H;
            if (hovering(mouseX, mouseY, 12, LIST_Y + row * ROW_H, imageWidth - 24, ROW_H)) {
                graphics.fill(leftPos + 12, y, leftPos + imageWidth - 12, y + ROW_H, 0x302E8F7E);
            }
            graphics.item(new ItemStack(entry.block()), leftPos + 14, y + 1);
            graphics.text(font, font.plainSubstrByWidth(entry.block().getName().getString(), COL_POS - COL_NAME - 6),
                    leftPos + COL_NAME, y + 5, TechGui.TEXT_LIGHT, false);
            // Coordenadas clicáveis: destacam a máquina no mundo
            String coords = entry.pos().getX() + ", " + entry.pos().getY() + ", " + entry.pos().getZ();
            boolean lit = com.atomcraft.client.MachineHighlight.isHighlighted(entry.pos());
            boolean overCoords = hovering(mouseX, mouseY, COL_POS - 2, LIST_Y + row * ROW_H + 2, font.width(coords) + 4, 13);
            int coordColor = lit ? 0xFF7FFFE0 : overCoords ? TechGui.TEXT_TEAL : TechGui.TEXT_DIM;
            graphics.text(font, coords, leftPos + COL_POS, y + 5, coordColor, false);
            if (lit || overCoords) graphics.fill(leftPos + COL_POS, y + 14, leftPos + COL_POS + font.width(coords), y + 15, coordColor);
            MachineStatus status = entry.status() >= 0 && entry.status() < statuses.length ? statuses[entry.status()] : MachineStatus.IDLE;
            graphics.text(font, font.plainSubstrByWidth(status.label().getString(), COL_PRIORITY - COL_STATUS - 6),
                    leftPos + COL_STATUS, y + 5, statusColor(status), false);
            int px = COL_PRIORITY;
            TechGui.button(graphics, font, leftPos + px, y + 2, 12, 13, "-", hovering(mouseX, mouseY, px, LIST_Y + row * ROW_H + 2, 12, 13),
                    entry.priority() > MachineBlockEntity.MIN_PRIORITY);
            String value = (entry.priority() > 0 ? "+" : "") + entry.priority();
            graphics.text(font, value, leftPos + px + 25 - font.width(value) / 2, y + 5,
                    entry.priority() == 0 ? TechGui.TEXT_DIM : TechGui.TEXT_TEAL, false);
            TechGui.button(graphics, font, leftPos + px + 38, y + 2, 12, 13, "+", hovering(mouseX, mouseY, px + 38, LIST_Y + row * ROW_H + 2, 12, 13),
                    entry.priority() < MachineBlockEntity.MAX_PRIORITY);
        }
        if (machines.size() > ROWS) {
            // Barra de rolagem
            int trackY = topPos + LIST_Y, trackH = ROWS * ROW_H;
            int thumbH = Math.max(12, trackH * ROWS / machines.size());
            int thumbY = trackY + (trackH - thumbH) * scroll / (machines.size() - ROWS);
            graphics.fill(leftPos + imageWidth - 16, trackY, leftPos + imageWidth - 14, trackY + trackH, TechGui.GLASS_EDGE_DIM);
            graphics.fill(leftPos + imageWidth - 16, thumbY, leftPos + imageWidth - 14, thumbY + thumbH, TechGui.GLASS_EDGE);
        }
    }

    private void click() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        int mx = (int) event.x(), my = (int) event.y();
        for (int i = 0; i < 2; i++) {
            if (hovering(mx, my, MODE_X + i * (MODE_W + 2), STORAGE_Y, MODE_W, MODE_H)) {
                machinesMode = i == 1;
                click();
                return true;
            }
        }
        if (machinesMode) {
            List<TerminalDataPayload.Entry> machines = menu.machines();
            for (int row = 0; row < ROWS && scroll + row < machines.size(); row++) {
                TerminalDataPayload.Entry entry = machines.get(scroll + row);
                int y = LIST_Y + row * ROW_H + 2;
                String coords = entry.pos().getX() + ", " + entry.pos().getY() + ", " + entry.pos().getZ();
                if (hovering(mx, my, COL_POS - 2, y, font.width(coords) + 4, 13)) {
                    com.atomcraft.client.MachineHighlight.toggle(entry.pos(), entry.block().getName());
                    click();
                    return true;
                }
                int delta = hovering(mx, my, COL_PRIORITY, y, 12, 13) ? -1 : hovering(mx, my, COL_PRIORITY + 38, y, 12, 13) ? 1 : 0;
                if (delta == 0) continue;
                if (Minecraft.getInstance().hasShiftDown()) delta *= 5;
                int priority = Math.clamp(entry.priority() + delta, MachineBlockEntity.MIN_PRIORITY, MachineBlockEntity.MAX_PRIORITY);
                ClientPacketDistributor.sendToServer(new TerminalActionPayload(menu.pos(), TerminalActionPayload.PRIORITY, entry.pos(), priority, 0));
                click();
                return true;
            }
            return super.mouseClicked(event, doubleClick);
        }
        ChemicalElement element = hovered(mx, my);
        if (element != null) {
            selected = element == selected ? null : element;
            click();
            return true;
        }
        if (selected != null) {
            for (int i = 0; i <= STEPS.length; i++) {
                if (!hovering(mx, my, stepX(i), EDITOR_Y + 3, STEP_W, 14)) continue;
                long current = menu.reserves().get(selected);
                long step = i < STEPS.length ? STEPS[i] * (Minecraft.getInstance().hasShiftDown() ? 10 : 1) : 0;
                long value = i < STEPS.length ? Math.max(0, current + step) : 0;
                ClientPacketDistributor.sendToServer(new TerminalActionPayload(menu.pos(), TerminalActionPayload.RESERVE, menu.pos(), selected.ordinal(), value));
                click();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (machinesMode && hovering((int) mouseX, (int) mouseY, 12, LIST_Y, imageWidth - 24, ROWS * ROW_H)) {
            scroll = Math.max(0, Math.min(Math.max(0, menu.machines().size() - ROWS), scroll - (int) Math.signum(scrollY)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private @Nullable ChemicalElement hovered(int mouseX, int mouseY) {
        if (machinesMode) return null;
        for (ChemicalElement element : ChemicalElement.values()) {
            int[] pos = cell(element);
            if (hovering(mouseX, mouseY, pos[0], pos[1], CELL_W, CELL_H - 1)) return element;
        }
        return null;
    }

    @Override
    protected void extractTooltips(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        ChemicalElement element = hovered(mouseX, mouseY);
        if (element != null) {
            long amount = ClientState.networkTotals().get(element);
            long used = ClientState.networkUsed();
            String share = used <= 0 ? "0" : String.format("%.1f", amount * 100.0 / used);
            Component amountLine = Component.translatable("gui.atomcraft.element_amount", String.format("%,d", amount), share);
            List<Component> lines = new java.util.ArrayList<>(ClientState.isDiscovered(element)
                    ? List.of(TechGui.elementName(element),
                            Component.translatable("gui.atomcraft.atomic_number", element.atomicNumber(),
                                    String.format("%.3f", element.atomicMass())),
                            amountLine)
                    : List.of(TechGui.elementName(element),
                            Component.translatable("gui.atomcraft.unknown_hint"),
                            amountLine));
            long reserve = menu.reserves().get(element);
            if (reserve > 0) lines.add(Component.translatable("gui.atomcraft.reserve_tooltip", String.format("%,d", reserve)).withColor(0xFFFFB040));
            lines.add(Component.translatable("gui.atomcraft.reserve_click").withColor(TechGui.TEXT_DIM));
            tooltip(graphics, mouseX, mouseY, lines.toArray(Component[]::new));
        } else if (hovering(mouseX, mouseY, STORAGE_X, STORAGE_Y, imageWidth - 9 - STORAGE_X, 20)) {
            tooltip(graphics, mouseX, mouseY, storageTooltip());
        } else if (!machinesMode && selected != null && mouseY >= topPos + EDITOR_Y && mouseY < topPos + EDITOR_Y + 20
                && mouseX < leftPos + stepX(0)) {
            tooltip(graphics, mouseX, mouseY, TechGui.elementName(selected),
                    Component.translatable("gui.atomcraft.reserve_tooltip", String.format("%,d", menu.reserves().get(selected))).withColor(0xFFFFB040),
                    Component.translatable("gui.atomcraft.element_amount_short", String.format("%,d", ClientState.networkTotals().get(selected))));
        } else if (!machinesMode && selected != null && mouseY >= topPos + EDITOR_Y && mouseY < topPos + EDITOR_Y + 20
                && mouseX >= leftPos + stepX(0)) {
            tooltip(graphics, mouseX, mouseY, Component.translatable("gui.atomcraft.reserve_step_hint"));
        } else if (machinesMode && mouseX >= leftPos + COL_POS - 2 && mouseX < leftPos + COL_STATUS - 4 && mouseY >= topPos + LIST_Y
                && mouseY < topPos + LIST_Y + ROWS * ROW_H && scroll + (mouseY - topPos - LIST_Y) / ROW_H < menu.machines().size()) {
            var entry = menu.machines().get(scroll + (mouseY - topPos - LIST_Y) / ROW_H);
            tooltip(graphics, mouseX, mouseY, Component.translatable(com.atomcraft.client.MachineHighlight.isHighlighted(entry.pos())
                    ? "gui.atomcraft.highlight_off" : "gui.atomcraft.highlight_on"));
        } else if (machinesMode && mouseX >= leftPos + COL_STATUS && mouseX < leftPos + COL_PRIORITY && mouseY >= topPos + LIST_Y
                && mouseY < topPos + LIST_Y + ROWS * ROW_H && scroll + (mouseY - topPos - LIST_Y) / ROW_H < menu.machines().size()) {
            int status = menu.machines().get(scroll + (mouseY - topPos - LIST_Y) / ROW_H).status();
            MachineStatus[] statuses = MachineStatus.values();
            if (status >= 0 && status < statuses.length) tooltip(graphics, mouseX, mouseY, statuses[status].label());
        } else if (machinesMode && mouseX >= leftPos + COL_PRIORITY && mouseY >= topPos + LIST_Y && mouseY < topPos + LIST_Y + ROWS * ROW_H) {
            tooltip(graphics, mouseX, mouseY, Component.translatable("gui.atomcraft.priority_hint"),
                    Component.translatable("gui.atomcraft.priority_hint2").withColor(TechGui.TEXT_DIM));
        } else if (machinesMode && mouseY >= topPos + LIST_Y - 16 && mouseY < topPos + LIST_Y - 3 && mouseX >= leftPos + COL_PRIORITY) {
            tooltip(graphics, mouseX, mouseY, Component.translatable("gui.atomcraft.priority_hint"));
        }
    }
}
