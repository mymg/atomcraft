package com.atomcraft.client.screen;

import com.atomcraft.organic.OrganicReconstructorMenu;
import com.atomcraft.chemistry.ChemicalElement;
import com.atomcraft.client.ClientState;
import com.atomcraft.network.ReconstructSelectPayload;
import com.atomcraft.upgrade.UpgradeType;
import com.atomcraft.chemistry.Composition;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Reconstrutor Orgânico: grade com os mobs escaneados (ovo de spawn como ícone; clique para escolher, roda do mouse
 * para rolar), custo do escolhido embaixo e a saída da simulação na linha de baixo.
 */
public class OrganicReconstructorScreen extends MachineScreen<OrganicReconstructorMenu> {

    private static final int GRID_X = 26, GRID_Y = 25, CELL = 20, COLUMNS = 6, ROWS = 2, COST_Y = 65;

    private int scroll;
    private int lastMouseX, lastMouseY;

    public OrganicReconstructorScreen(OrganicReconstructorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, OrganicReconstructorMenu.WIDTH, OrganicReconstructorMenu.HEIGHT);
    }

    private List<EntityType<?>> recipes() {
        List<EntityType<?>> list = new ArrayList<>();
        for (Identifier id : ClientState.mobs()) {
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
            if (type != null) list.add(type);
        }
        return list;
    }

    private static ItemStack icon(EntityType<?> type) {
        return net.minecraft.world.item.SpawnEggItem.byId(type).map(ItemStack::new)
                .orElseGet(() -> new ItemStack(com.atomcraft.organic.ModOrganic.BIO_SCANNER.get()));
    }

    private static @Nullable Composition cost(EntityType<?> type) {
        Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        return ClientState.mobCost(id);
    }

    private int maxScroll(int count) {
        return Math.max(0, (count + COLUMNS - 1) / COLUMNS - ROWS);
    }

    @Override
    protected void extractPanels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        TechGui.glass(graphics, leftPos + 22, topPos + 21, 133, 60);
    }

    @Override
    protected void extractMachine(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        float energy = menu.capacity() <= 0 ? 0 : (float) menu.energy() / menu.capacity();
        TechGui.verticalBar(graphics, leftPos + 9, topPos + 21, 11, 60, energy, TechGui.ENERGY);
        TechGui.verticalBar(graphics, leftPos + 158, topPos + 21, 11, 60, menu.progress(), TechGui.PROGRESS);

        List<EntityType<?>> recipes = recipes();
        scroll = Math.clamp(scroll, 0, maxScroll(recipes.size()));
        EntityType<?> selected = menu.selected();
        for (int i = 0; i < COLUMNS * ROWS; i++) {
            int index = i + scroll * COLUMNS;
            if (index >= recipes.size()) break;
            int x = leftPos + GRID_X + (i % COLUMNS) * CELL, y = topPos + GRID_Y + (i / COLUMNS) * CELL;
            EntityType<?> target = recipes.get(index);
            boolean isSelected = target == selected;
            boolean hover = mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18;
            graphics.fill(x, y, x + 18, y + 18, isSelected ? TechGui.SELECTED : hover ? TechGui.SLOT_LIGHT : TechGui.SLOT_BG);
            if (isSelected) {
                graphics.fill(x, y, x + 18, y + 1, TechGui.GLASS_EDGE);
                graphics.fill(x, y + 17, x + 18, y + 18, TechGui.GLASS_EDGE);
            }
            graphics.item(icon(target), x + 1, y + 1);
        }
        // Barrinha de rolagem quando há mais de 2 linhas
        int max = maxScroll(recipes.size());
        if (max > 0) {
            int trackY = topPos + GRID_Y, trackH = ROWS * CELL - 2, thumbH = Math.max(6, trackH * ROWS / (ROWS + max));
            int thumbY = trackY + (trackH - thumbH) * scroll / max;
            graphics.fill(leftPos + 148, trackY, leftPos + 150, trackY + trackH, TechGui.SLOT_BG);
            graphics.fill(leftPos + 148, thumbY, leftPos + 150, thumbY + thumbH, TechGui.GLASS_EDGE);
        }
        if (recipes.isEmpty()) {
            graphics.text(font, Component.translatable("gui.atomcraft.reconstructor_none_1"), leftPos + GRID_X, topPos + 30, TechGui.TEXT_DIM, false);
            graphics.text(font, Component.translatable("gui.atomcraft.reconstructor_none_2"), leftPos + GRID_X, topPos + 41, TechGui.TEXT_DIM, false);
        }

        Composition selectedCost = menu.selected() == null ? null : cost(menu.selected());
        if (selectedCost != null) {
            int i = 0;
            for (var entry : selectedCost.elements().entrySet()) {
                if (i >= 6) break;
                int bx = leftPos + GRID_X + i * 21, by = topPos + COST_Y;
                TechGui.badge(graphics, font, bx, by, entry.getKey(), ClientState.networkTotals().get(entry.getKey()) < entry.getValue());
                String amount = TechGui.shortAmount(entry.getValue());
                TechGui.smallText(graphics, font, amount, bx + 17 - TechGui.smallWidth(font, amount), by + 13, 0xFFFFFFFF, true);
                i++;
            }
        } else if (!recipes.isEmpty()) {
            graphics.text(font, Component.translatable("gui.atomcraft.select_item"), leftPos + GRID_X, topPos + COST_Y + 4, TechGui.TEXT_DIM, false);
        }

        storageRow(graphics, 9, 108, 169);
        graphics.text(font, font.plainSubstrByWidth(menu.status().label().getString(), 96), leftPos + 9, topPos + 119,
                statusColor(menu.status()), false);
    }

    private @Nullable EntityType<?> recipeAt(double mouseX, double mouseY) {
        List<EntityType<?>> recipes = recipes();
        for (int i = 0; i < COLUMNS * ROWS; i++) {
            int index = i + scroll * COLUMNS;
            if (index >= recipes.size()) break;
            int x = leftPos + GRID_X + (i % COLUMNS) * CELL, y = topPos + GRID_Y + (i / COLUMNS) * CELL;
            if (mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18) return recipes.get(index);
        }
        return null;
    }

    private Map.@Nullable Entry<ChemicalElement, Long> costAt(double mouseX, double mouseY) {
        Composition selectedCost = menu.selected() == null ? null : cost(menu.selected());
        if (selectedCost == null) return null;
        int i = 0;
        for (var entry : selectedCost.elements().entrySet()) {
            int bx = leftPos + GRID_X + i * 21, by = topPos + COST_Y;
            if (mouseX >= bx && mouseX < bx + 16 && mouseY >= by && mouseY < by + 16) return entry;
            if (++i >= 6) break;
        }
        return null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int[] areaButton = event.button() == 0 ? areaButtonAt(event.x(), event.y()) : null;
        if (areaButton != null) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
            int delta = areaButton[1] * (Minecraft.getInstance().hasShiftDown() ? 4 : 1);
            for (int i = 0; i < Math.max(1, Math.abs(delta)); i++) {
                ClientPacketDistributor.sendToServer(new com.atomcraft.network.ReconstructAreaPayload(menu.pos(), areaButton[0], Integer.signum(delta)));
            }
            return true;
        }
        EntityType<?> clicked = event.button() == 0 ? recipeAt(event.x(), event.y()) : null;
        if (clicked != null) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
            boolean stop = clicked == menu.selected();
            ClientPacketDistributor.sendToServer(new ReconstructSelectPayload(menu.pos(),
                    stop ? "" : String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(clicked))));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    // ---------- Aba "Área": tamanho e deslocamento da área de spawn + holograma ----------

    private static final String[] AREA_LABELS = {"gui.atomcraft.area_size_x", "gui.atomcraft.area_size_y", "gui.atomcraft.area_size_z",
            "gui.atomcraft.area_offset_x", "gui.atomcraft.area_offset_y", "gui.atomcraft.area_offset_z"};
    private static final int AREA_ROW_Y = 13, AREA_ROW_H = 12, MINUS_X = 44, PLUS_X = 63, BUTTON = 9;

    @Override
    protected @Nullable Component extraTab() {
        return Component.translatable("gui.atomcraft.spawn_area");
    }

    @Override
    protected String[] extraTabIcon() {
        return new String[]{"###...###", "#.......#", "#..###..#", "...#.#...", "...#.#...", "#..###..#", "#.......#", "###...###"};
    }

    @Override
    protected int extraPanelHeight() {
        return 112;
    }

    private int hologramY() {
        return AREA_ROW_Y + 6 * AREA_ROW_H + 3;
    }

    @Override
    protected void extractExtraPanel(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.text(font, Component.translatable("gui.atomcraft.spawn_area"), x, y, TechGui.TEXT_TEAL, false);
        int mouseX = lastMouseX, mouseY = lastMouseY;
        for (int i = 0; i < 6; i++) {
            int rowY = y + AREA_ROW_Y + i * AREA_ROW_H;
            graphics.text(font, Component.translatable(AREA_LABELS[i]), x, rowY + 1, i < 3 ? TechGui.TEXT_LIGHT : TechGui.TEXT_DIM, false);
            TechGui.button(graphics, font, x + MINUS_X, rowY, BUTTON, BUTTON, "-", inside(mouseX, mouseY, x + MINUS_X, rowY, BUTTON, BUTTON), true);
            String value = String.valueOf(menu.area(i));
            graphics.text(font, value, x + MINUS_X + BUTTON + (PLUS_X - MINUS_X - BUTTON - font.width(value)) / 2 + 1, rowY + 1, 0xFFFFFFFF, false);
            TechGui.button(graphics, font, x + PLUS_X, rowY, BUTTON, BUTTON, "+", inside(mouseX, mouseY, x + PLUS_X, rowY, BUTTON, BUTTON), true);
        }
        int hy = y + hologramY();
        TechGui.button(graphics, font, x, hy, 72, 12, Component.translatable(menu.hologram() ? "gui.atomcraft.hologram_on" : "gui.atomcraft.hologram_off").getString(),
                inside(mouseX, mouseY, x, hy, 72, 12), menu.hologram());
    }

    private static boolean inside(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    /** Clique num botão da aba "Área": índice e +1/-1 (índice 6 = holograma), ou null. */
    private int @Nullable [] areaButtonAt(double mouseX, double mouseY) {
        if (!extraPanelOpen()) return null;
        int x = extraPanelX(), y = extraPanelY();
        for (int i = 0; i < 6; i++) {
            int rowY = y + AREA_ROW_Y + i * AREA_ROW_H;
            if (inside(mouseX, mouseY, x + MINUS_X, rowY, BUTTON, BUTTON)) return new int[]{i, -1};
            if (inside(mouseX, mouseY, x + PLUS_X, rowY, BUTTON, BUTTON)) return new int[]{i, 1};
        }
        if (inside(mouseX, mouseY, x, y + hologramY(), 72, 12)) return new int[]{6, 0};
        return null;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (hovering((int) mouseX, (int) mouseY, GRID_X, GRID_Y, COLUMNS * CELL + 6, ROWS * CELL)) {
            scroll = Math.clamp(scroll - (int) Math.signum(scrollY), 0, maxScroll(recipes().size()));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    protected void extractTooltips(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        EntityType<?> hovered = recipeAt(mouseX, mouseY);
        var cost = costAt(mouseX, mouseY);
        if (hovered != null) {
            List<Component> lines = new ArrayList<>();
            lines.add(hovered.getDescription());
            Composition hoveredCost = cost(hovered);
            if (hoveredCost != null) lines.add(Component.literal(ClientState.formula(hoveredCost)));
            lines.add(Component.translatable(installedUpgrades(UpgradeType.SIMULATION) > 0
                    ? "gui.atomcraft.reconstructor_simulates" : "gui.atomcraft.reconstructor_spawns_area"));
            lines.add(Component.translatable(hovered == menu.selected() ? "gui.atomcraft.click_to_stop" : "gui.atomcraft.click_to_select"));
            tooltip(graphics, mouseX, mouseY, lines.toArray(Component[]::new));
        } else if (cost != null) {
            tooltip(graphics, mouseX, mouseY, TechGui.elementName(cost.getKey()),
                    Component.translatable("gui.atomcraft.cost_amount", cost.getValue(),
                            GuiUtil.formatAmount(ClientState.networkTotals().get(cost.getKey()))));
        } else if (hovering(mouseX, mouseY, 9, 21, 11, 60)) {
            tooltip(graphics, mouseX, mouseY, energyTooltip(menu.energy(), menu.capacity()));
        } else if (hovering(mouseX, mouseY, 158, 21, 11, 60)) {
            tooltip(graphics, mouseX, mouseY, menu.status().label(), Component.literal(Math.round(menu.progress() * 100) + "%"));
        } else if (hovering(mouseX, mouseY, 9, 118, 96, 10)) {
            tooltip(graphics, mouseX, mouseY, menu.status().label());
        } else if (hovering(mouseX, mouseY, 9, 108, 160, 20)) {
            tooltip(graphics, mouseX, mouseY, storageTooltip());
        }
    }
}
