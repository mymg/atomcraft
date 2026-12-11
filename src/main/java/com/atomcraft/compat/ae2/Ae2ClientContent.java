package com.atomcraft.compat.ae2;

import appeng.client.api.AEKeyRenderer;
import appeng.client.api.AEKeyRendering;
import com.atomcraft.client.screen.TechGui;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

import java.util.List;

/** Desenho dos elementos nos terminais do AE2 (o mesmo selo dos elementos das máquinas). */
public final class Ae2ClientContent {

    private Ae2ClientContent() {}

    public static void init() {
        // JEI: o "+" das receitas leva os elementos para o Terminal de Codificação de Padrões
        if (net.neoforged.fml.ModList.get().isLoaded("jei")) {
            boolean registered = Ae2JeiConverter.register();
            com.atomcraft.AtomCraft.LOGGER.info("AtomCraft AE2: desenho dos elementos e conversor do JEI registrados ({})", registered);
        }
        AEKeyRendering.register(ElementKeyType.TYPE, ElementKey.class, new AEKeyRenderer<ElementKey, Object>() {
            @Override
            public void drawInGui(Minecraft minecraft, GuiGraphicsExtractor graphics, int x, int y, ElementKey key) {
                TechGui.badge(graphics, minecraft.font, x, y, key.element());
            }

            @Override
            public Class<Object> stateClass() {
                return Object.class;
            }

            @Override
            public Object createState() {
                return new Object();
            }

            @Override
            public void extract(Object state, ElementKey key, Level level, int seed) {}

            @Override
            public void submit(PoseStack poseStack, Object state, SubmitNodeCollector collector, int light) {}

            @Override
            public List<Component> getTooltip(ElementKey key) {
                return List.of(Component.translatable(key.element().translationKey()),
                        Component.literal(key.element().symbol()).withStyle(ChatFormatting.GRAY),
                        Component.literal("AtomCraft").withStyle(ChatFormatting.BLUE, ChatFormatting.ITALIC));
            }
        });
    }
}
