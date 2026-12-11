package com.atomcraft.compat.jei;

import com.atomcraft.AtomCraft;
import com.atomcraft.chemistry.ChemicalElement;
import com.atomcraft.client.ClientState;
import com.atomcraft.client.screen.TechGui;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.TooltipFlag;

import java.util.Arrays;
import java.util.List;

/**
 * Elementos químicos como ingredientes do JEI. Aparecem na lista com o ícone redondo do Terminal de
 * Elementos (só os já descobertos); "R" num elemento mostra os itens que o dão no Atomizador e "U" mostra
 * as ligas e sínteses que o usam.
 */
public final class ElementIngredient {

    /** Um elemento com quantidade (nas receitas; na lista do JEI a quantidade é 1). */
    public record ElementStack(ChemicalElement element, long amount) {
        public static final com.mojang.serialization.Codec<ElementStack> CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.create(i -> i.group(
                ChemicalElement.CODEC.fieldOf("element").forGetter(ElementStack::element),
                com.mojang.serialization.Codec.LONG.optionalFieldOf("amount", 1L).forGetter(ElementStack::amount)).apply(i, ElementStack::new));

        public static ElementStack of(ChemicalElement element) {
            return new ElementStack(element, 1);
        }
    }

    public static final IIngredientType<ElementStack> TYPE = new IIngredientType<>() {
        @Override
        public Class<? extends ElementStack> getIngredientClass() {
            return ElementStack.class;
        }

        @Override
        public String getUid() {
            return "atomcraft:element";
        }
    };

    private ElementIngredient() {}

    public static List<ElementStack> all() {
        return Arrays.stream(ChemicalElement.values()).map(ElementStack::of).toList();
    }

    public static List<ElementStack> discovered() {
        return Arrays.stream(ChemicalElement.values()).filter(ClientState::isDiscovered).map(ElementStack::of).toList();
    }

    static final class Helper implements IIngredientHelper<ElementStack> {
        @Override
        public IIngredientType<ElementStack> getIngredientType() {
            return TYPE;
        }

        @Override
        public String getDisplayName(ElementStack stack) {
            ChemicalElement element = stack.element();
            return Component.translatable(element.translationKey()).getString() + " (" + element.symbol() + ")";
        }

        @Override
        public Object getUid(ElementStack stack, UidContext context) {
            return stack.element().symbol();
        }

        @Override
        public Identifier getIdentifier(ElementStack stack) {
            return AtomCraft.id("element/" + stack.element().symbol().toLowerCase());
        }

        @Override
        public String getDisplayModId(ElementStack stack) {
            return AtomCraft.MOD_ID;
        }

        @Override
        public ElementStack copyIngredient(ElementStack stack) {
            return stack;
        }

        @Override
        public String getErrorInfo(ElementStack stack) {
            return stack == null ? "null" : stack.element().symbol() + " x" + stack.amount();
        }
    }

    static final class Renderer implements IIngredientRenderer<ElementStack> {
        @Override
        public void render(GuiGraphicsExtractor graphics, ElementStack stack) {
            TechGui.badge(graphics, Minecraft.getInstance().font, 0, 0, stack.element());
        }

        @Override
        public List<Component> getTooltip(ElementStack stack, TooltipFlag flag) {
            ChemicalElement element = stack.element();
            if (!ClientState.isDiscovered(element)) return List.of(TechGui.elementName(element));
            return List.of(TechGui.elementName(element),
                    Component.translatable("jei.atomcraft.element_number", element.atomicNumber()).withStyle(ChatFormatting.GRAY),
                    Component.translatable("jei.atomcraft.element_hint").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
