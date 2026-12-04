package com.atomcraft.client;

import com.atomcraft.fluid.RatedTransport;
import net.minecraft.world.item.BlockItem;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Mostra a taxa de transporte no tooltip dos itens de canos/tubos ({@link RatedTransport}). */
public final class TransportTooltip {

    private TransportTooltip() {}

    public static void onTooltip(ItemTooltipEvent event) {
        if (event.getItemStack().getItem() instanceof BlockItem item && item.getBlock() instanceof RatedTransport rated) {
            event.getToolTip().add(Math.min(1, event.getToolTip().size()), rated.rateLine());
        }
    }
}
