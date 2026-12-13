package com.atomcraft.anvil;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/** Núcleo de Encantamento Único: vai no slot da direita da Bigorna Elétrica (com o módulo de Encantamentos Únicos). */
public class UniqueCoreItem extends Item {

    private final UniqueEnchantments enchantment;

    public UniqueCoreItem(Properties properties, UniqueEnchantments enchantment) {
        super(properties);
        this.enchantment = enchantment;
    }

    public UniqueEnchantments enchantment() {
        return enchantment;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("enchantment.atomcraft." + enchantment.id()).withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.accept(Component.translatable("enchantment.atomcraft." + enchantment.id() + ".desc").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("tooltip.atomcraft.unique_core_hint").withStyle(ChatFormatting.DARK_GRAY));
    }
}
