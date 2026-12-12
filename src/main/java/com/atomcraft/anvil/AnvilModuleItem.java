package com.atomcraft.anvil;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/** Módulo da Bigorna Elétrica: vai nos slots do painel ao lado da bigorna. */
public class AnvilModuleItem extends Item {

    private final AnvilModule type;
    private final int tier;

    public AnvilModuleItem(Properties properties, AnvilModule type, int tier) {
        super(properties);
        this.type = type;
        this.tier = tier;
    }

    public AnvilModule type() {
        return type;
    }

    public int tier() {
        return tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable(type.translationKey() + ".desc", 25 * tier).withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("tooltip.atomcraft.anvil_module_hint").withStyle(ChatFormatting.DARK_GRAY));
    }
}
