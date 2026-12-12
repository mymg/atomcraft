package com.atomcraft.client.screen;

import com.atomcraft.brewing.BrewingMachineMenu;
import com.atomcraft.brewing.PotionRecipes;
import com.atomcraft.chemistry.ChemicalElement;
import com.atomcraft.client.ClientState;
import com.atomcraft.network.BrewSelectPayload;
import com.atomcraft.upgrade.UpgradeType;
import com.atomcraft.upgrade.Upgrades;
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
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Máquina de Poções: grade com as poções desbloqueadas (clique para escolher, roda do mouse para rolar), custo da
 * escolhida embaixo, garrafas e saída na linha de baixo.
 */
public class BrewingMachineScreen extends MachineScreen<BrewingMachineMenu> {

    private static final int GRID_X = 26, GRID_Y = 25, CELL = 20, COLUMNS = 6, ROWS = 2, COST_Y = 65;

    private int scroll;

    public BrewingMachineScreen(BrewingMachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, BrewingMachineMenu.WIDTH, BrewingMachineMenu.HEIGHT);
    }

    private List<PotionRecipes.Recipe> recipes() {
        var level = Minecraft.getInstance().level;
        if (level == null) return List.of();
        List<PotionRecipes.Recipe> list = new ArrayList<>(PotionRecipes.available(level.potionBrewing(), true, ClientState.potionEffects()));
        list.sort(Comparator.comparingInt(recipe -> recipe.target().formIndex()));
        return list;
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
        float energy = menu.capacity() <= 0 ? 0 : (float) menu.energy() / menu.capacity();
        TechGui.verticalBar(graphics, leftPos + 9, topPos + 21, 11, 60, energy, TechGui.ENERGY);
        TechGui.verticalBar(graphics, leftPos + 158, topPos + 21, 11, 60, menu.progress(), TechGui.PROGRESS);

        List<PotionRecipes.Recipe> recipes = recipes();
        scroll = Math.clamp(scroll, 0, maxScroll(recipes.size()));
        PotionRecipes.Target selected = menu.selected();
        for (int i = 0; i < COLUMNS * ROWS; i++) {
            int index = i + scroll * COLUMNS;
            if (index >= recipes.size()) break;
            int x = leftPos + GRID_X + (i % COLUMNS) * CELL, y = topPos + GRID_Y + (i / COLUMNS) * CELL;
            PotionRecipes.Target target = recipes.get(index).target();
            boolean isSelected = target.equals(selected);
            boolean hover = mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18;
            graphics.fill(x, y, x + 18, y + 18, isSelected ? TechGui.SELECTED : hover ? TechGui.SLOT_LIGHT : TechGui.SLOT_BG);
            if (isSelected) {
                graphics.fill(x, y, x + 18, y + 1, TechGui.GLASS_EDGE);
                graphics.fill(x, y + 17, x + 18, y + 18, TechGui.GLASS_EDGE);
            }
            graphics.item(target.stack(), x + 1, y + 1);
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
            graphics.text(font, Component.translatable("gui.atomcraft.brewing_none_1"), leftPos + GRID_X, topPos + 30, TechGui.TEXT_DIM, false);
            graphics.text(font, Component.translatable("gui.atomcraft.brewing_none_2"), leftPos + GRID_X, topPos + 41, TechGui.TEXT_DIM, false);
        }

        PotionRecipes.Recipe recipe = selectedRecipe();
        if (recipe != null && recipe.cost() != null) {
            int i = 0;
            for (var entry : recipe.cost().elements().entrySet()) {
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

    private PotionRecipes.@Nullable Recipe selectedRecipe() {
        var level = Minecraft.getInstance().level;
        PotionRecipes.Target selected = menu.selected();
        return level == null || selected == null ? null : PotionRecipes.get(level.potionBrewing(), true, selected);
    }

    private PotionRecipes.@Nullable Recipe recipeAt(double mouseX, double mouseY) {
        List<PotionRecipes.Recipe> recipes = recipes();
        for (int i = 0; i < COLUMNS * ROWS; i++) {
            int index = i + scroll * COLUMNS;
            if (index >= recipes.size()) break;
            int x = leftPos + GRID_X + (i % COLUMNS) * CELL, y = topPos + GRID_Y + (i / COLUMNS) * CELL;
            if (mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18) return recipes.get(index);
        }
        return null;
    }

    private Map.@Nullable Entry<ChemicalElement, Long> costAt(double mouseX, double mouseY) {
        PotionRecipes.Recipe recipe = selectedRecipe();
        if (recipe == null || recipe.cost() == null) return null;
        int i = 0;
        for (var entry : recipe.cost().elements().entrySet()) {
            int bx = leftPos + GRID_X + i * 21, by = topPos + COST_Y;
            if (mouseX >= bx && mouseX < bx + 16 && mouseY >= by && mouseY < by + 16) return entry;
            if (++i >= 6) break;
        }
        return null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        PotionRecipes.Recipe clicked = event.button() == 0 ? recipeAt(event.x(), event.y()) : null;
        if (clicked != null) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
            PotionRecipes.Target target = clicked.target();
            boolean stop = target.equals(menu.selected());
            ClientPacketDistributor.sendToServer(new BrewSelectPayload(menu.pos(),
                    stop ? 0 : BuiltInRegistries.POTION.getId(target.potion().value()) + 1, target.formIndex()));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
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
        PotionRecipes.Recipe hovered = recipeAt(mouseX, mouseY);
        var cost = costAt(mouseX, mouseY);
        if (hovered != null) {
            ItemStack stack = hovered.target().stack();
            List<Component> lines = new ArrayList<>(getTooltipFromItem(Minecraft.getInstance(), stack));
            if (hovered.cost() != null) {
                lines.add(Component.translatable("gui.atomcraft.brewing_batch", PotionRecipes.BATCH));
                lines.add(Component.literal(ClientState.formula(hovered.cost())));
                int speed = installedUpgrades(UpgradeType.SPEED);
                lines.add(Component.translatable("gui.atomcraft.energy_cost", String.format("%,d",
                        Upgrades.energy(hovered.energy(), speed, installedUpgrades(UpgradeType.EFFICIENCY)))));
                lines.add(Component.translatable("gui.atomcraft.time", GuiUtil.formatDuration(Upgrades.ticks(hovered.ticks(), speed, installedUpgrades(UpgradeType.CRYO)))));
            }
            lines.add(Component.translatable(hovered.target().equals(menu.selected()) ? "gui.atomcraft.click_to_stop" : "gui.atomcraft.click_to_select"));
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
