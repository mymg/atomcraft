package com.atomcraft.facade;

import com.atomcraft.registry.ModItems;
import net.neoforged.neoforge.registries.DeferredItem;

/** Item da Façade. */
public final class ModFacades {

    public static final DeferredItem<FacadeItem> FACADE = ModItems.ITEMS.registerItem("facade", FacadeItem::new);

    public static void init() {
        ModFacadeEntities.init();
    }

    private ModFacades() {}
}
