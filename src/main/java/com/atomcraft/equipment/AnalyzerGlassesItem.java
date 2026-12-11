package com.atomcraft.equipment;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/** Óculos Analisadores: no inventário, na cabeça ou no slot de cabeça do Curios, mostram a composição do bloco ou item mirado. */
public class AnalyzerGlassesItem extends Item implements com.geckolib.animatable.GeoItem {

    private final com.geckolib.animatable.instance.AnimatableInstanceCache geoCache = com.geckolib.util.GeckoLibUtil.createInstanceCache(this);

    /** Modelo GeckoLib {@code analyzer_glasses} (Blockbench, tipo Armor). */
    @Override
    public void createGeoRenderer(Consumer<com.geckolib.animatable.client.GeoRenderProvider> consumer) {
        consumer.accept(com.atomcraft.client.render.GeoArmors.provider("analyzer_glasses"));
    }

    @Override
    public void registerControllers(com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar controllers) {}

    @Override
    public com.geckolib.animatable.instance.AnimatableInstanceCache getAnimatableInstanceCache() {
        return geoCache;
    }

    public AnalyzerGlassesItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.atomcraft.analyzer_glasses").withStyle(ChatFormatting.GRAY));
    }
}
