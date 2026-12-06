package com.atomcraft.fluid;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/**
 * Bloco de transporte com taxa (canos e tubos): a taxa aparece no tooltip do item e no Jade.
 * Para um tubo novo mostrar a taxa, basta o bloco implementar esta interface.
 */
public interface RatedTransport {

    /** Quantidade movida (na unidade de {@link #transferUnitKey()}). */
    int transferRate();

    /** Chave de tradução da unidade, já com o período (ex.: "mB/t"). */
    default String transferUnitKey() {
        return "unit.atomcraft.pipe_fluid";
    }

    default Component rateLine() {
        return Component.translatable("tooltip.atomcraft.transfer_rate", String.format("%,d", transferRate()),
                Component.translatable(transferUnitKey())).withStyle(ChatFormatting.AQUA);
    }
}
