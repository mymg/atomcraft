package com.atomcraft.fluid;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/**
 * Bloco de transporte com taxa (canos e futuros tubos): a taxa aparece no tooltip do item e no Jade.
 * Para um tubo novo mostrar a taxa, basta o bloco implementar esta interface.
 */
public interface RatedTransport {

    /** Quantidade movida por tick. */
    int transferRate();

    /** Unidade da taxa (ex.: "mB"). */
    default String transferUnit() {
        return "mB";
    }

    default Component rateLine() {
        return Component.translatable("tooltip.atomcraft.transfer_rate", String.format("%,d", transferRate()), transferUnit())
                .withStyle(ChatFormatting.AQUA);
    }
}
