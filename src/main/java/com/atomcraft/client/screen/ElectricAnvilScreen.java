package com.atomcraft.client.screen;

import com.atomcraft.anvil.ElectricAnvilMenu;
import com.atomcraft.network.AnvilRenamePayload;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * Bigorna Elétrica: a tela da bigorna vanilla (renomear, custo em níveis) com um painel à direita com os 6 slots de
 * módulos, a energia guardada e a energia da operação.
 */
public class ElectricAnvilScreen extends AbstractContainerScreen<ElectricAnvilMenu> implements ContainerListener {

    private static final Identifier TEXT_FIELD_SPRITE = Identifier.withDefaultNamespace("container/anvil/text_field");
    private static final Identifier TEXT_FIELD_DISABLED_SPRITE = Identifier.withDefaultNamespace("container/anvil/text_field_disabled");
    private static final Identifier ERROR_SPRITE = Identifier.withDefaultNamespace("container/anvil/error");
    private static final Identifier ANVIL_LOCATION = Identifier.withDefaultNamespace("textures/gui/container/anvil.png");
    private static final boolean SHOWCASE = System.getenv("ATOMCRAFT_SHOWCASE") != null;
    /** Largura da bigorna vanilla; o painel dos módulos fica à direita, dentro de imageWidth (para o JEI não cobrir). */
    private static final int BASE_W = 176;
    private static final int PANEL_X = 178, PANEL_W = 46, PANEL_Y = 4, PANEL_H = 108;

    private EditBox name;
    private final Player player;

    public ElectricAnvilScreen(ElectricAnvilMenu menu, Inventory inventory, Component title) {
        // Mais larga que a bigorna vanilla: o painel dos módulos fica dentro da tela (o JEI não cobre)
        super(menu, inventory, title, PANEL_X + PANEL_W, 166);
        this.player = inventory.player;
        this.titleLabelX = 60;
        this.inventoryLabelY = imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        subInit();
        menu.addSlotListener(this);
    }

    @Override
    public void removed() {
        super.removed();
        menu.removeSlotListener(this);
    }

    @Override
    public void dataChanged(AbstractContainerMenu container, int id, int value) {}

    private void subInit() {
        name = new EditBox(font, leftPos + 62, topPos + 24, 103, 12, Component.translatable("container.repair"));
        name.setCanLoseFocus(false);
        name.setTextColor(-1);
        name.setTextColorUneditable(-1);
        name.setInvertHighlightedTextColor(false);
        name.setBordered(false);
        name.setMaxLength(50);
        name.setResponder(this::onNameChanged);
        name.setValue("");
        addRenderableWidget(name);
        name.setEditable(menu.getSlot(0).hasItem());
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        minecraft.player.experienceDisplayStartTick = minecraft.player.tickCount;
    }

    @Override
    protected void setInitialFocus() {
        setInitialFocus(name);
    }

    @Override
    public void resize(int width, int height) {
        String old = name.getValue();
        init(width, height);
        name.setValue(old);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isEscape()) {
            minecraft.player.closeContainer();
            return true;
        }
        return !name.keyPressed(event) && !name.canConsumeInput() ? super.keyPressed(event) : true;
    }

    private void onNameChanged(String text) {
        Slot slot = menu.getSlot(0);
        if (!slot.hasItem()) return;
        String newName = text;
        if (!slot.getItem().has(DataComponents.CUSTOM_NAME) && text.equals(slot.getItem().getHoverName().getString())) newName = "";
        if (menu.setItemName(newName)) ClientPacketDistributor.sendToServer(new AnvilRenamePayload(newName));
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym) {
        super.extractLabels(graphics, xm, ym);
        int cost = menu.getCost();
        if (cost <= 0) return;
        int color = 0xFF80FF20;
        Component line;
        if (cost >= 40 && !menu.noLimit() && !minecraft.player.hasInfiniteMaterials()) {
            line = Component.translatable("container.repair.expensive");
            color = 0xFFFF6060;
        } else if (!menu.getSlot(2).hasItem()) {
            line = null;
        } else {
            line = Component.translatable("container.repair.cost", cost);
            if (!menu.getSlot(2).mayPickup(player)) color = 0xFFFF6060;
        }
        if (line != null) {
            int tx = BASE_W - 8 - font.width(line) - 2;
            graphics.fill(tx - 2, 67, BASE_W - 8, 79, 0x4F000000);
            graphics.text(font, line, tx, 69, color);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        // Fundo da bigorna vanilla (176 de largura) e o ícone de erro
        graphics.blit(RenderPipelines.GUI_TEXTURED, ANVIL_LOCATION, leftPos, topPos, 0.0F, 0.0F, BASE_W, imageHeight, 256, 256);
        extractErrorIcon(graphics, leftPos, topPos);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, menu.getSlot(0).hasItem() ? TEXT_FIELD_SPRITE : TEXT_FIELD_DISABLED_SPRITE,
                leftPos + 59, topPos + 20, 110, 16);
        // Painel dos módulos e da energia
        int x = leftPos + PANEL_X, y = topPos + PANEL_Y;
        TechGui.frame(graphics, x, y, PANEL_W, PANEL_H);
        TechGui.smallText(graphics, font, Component.translatable("gui.atomcraft.anvil_modules").getString(), x + 5, y + 6, TechGui.TEXT_TEAL, false);
        for (int i = 0; i < 6; i++) {
            TechGui.slot(graphics, leftPos + ElectricAnvilMenu.MODULE_X + (i % 2) * 18, topPos + ElectricAnvilMenu.MODULE_Y + (i / 2) * 18);
        }
        float fraction = menu.capacity() <= 0 ? 0 : (float) menu.energy() / menu.capacity();
        TechGui.horizontalBar(graphics, x + 5, y + 78, PANEL_W - 10, 6, fraction, TechGui.ENERGY);
        TechGui.smallText(graphics, font, GuiUtil.formatAmount(menu.energy()) + " FE", x + 5, y + 88, TechGui.TEXT_LIGHT, false);
        if (menu.getCost() > 0) {
            int needColor = menu.energy() >= menu.energyNeeded() ? TechGui.TEXT_DIM : TechGui.TEXT_BAD;
            TechGui.smallText(graphics, font, "-" + GuiUtil.formatAmount(menu.energyNeeded()) + " FE", x + 5, y + 96, needColor, false);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (SHOWCASE) {
            // No print do CI, sem tooltip do mouse por cima
            super.extractRenderState(graphics, -1000, -1000, partialTick);
            return;
        }
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        int x = leftPos + PANEL_X + 5, y = topPos + PANEL_Y + 76;
        if (mouseX >= x && mouseX < x + PANEL_W - 10 && mouseY >= y && mouseY < y + 28) {
            graphics.setComponentTooltipForNextFrame(font, java.util.List.of(
                    Component.translatable("gui.atomcraft.energy", GuiUtil.formatAmount(menu.energy()), GuiUtil.formatAmount(menu.capacity())),
                    Component.translatable("gui.atomcraft.anvil_energy_hint").withColor(TechGui.TEXT_DIM)), mouseX, mouseY);
        }
    }

    private void extractErrorIcon(GuiGraphicsExtractor graphics, int xo, int yo) {
        if ((menu.getSlot(0).hasItem() || menu.getSlot(1).hasItem()) && !menu.getSlot(menu.getResultSlot()).hasItem()) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ERROR_SPRITE, xo + 99, yo + 45, 28, 21);
        }
    }

    @Override
    public void slotChanged(AbstractContainerMenu container, int slotIndex, ItemStack stack) {
        if (slotIndex == 0) {
            name.setValue(stack.isEmpty() ? "" : stack.getHoverName().getString());
            name.setEditable(!stack.isEmpty());
            setFocused(name);
        }
    }
}
