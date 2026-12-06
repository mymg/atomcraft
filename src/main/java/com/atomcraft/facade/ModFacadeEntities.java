package com.atomcraft.facade;

import com.atomcraft.registry.ModBlockEntities;
import com.atomcraft.registry.ModBlocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Block entity do Cabo Atômico (só para a Façade). */
public final class ModFacadeEntities {

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CableBlockEntity>> CABLE =
            ModBlockEntities.BLOCK_ENTITIES.register("cable", () -> new BlockEntityType<>(CableBlockEntity::new, ModBlocks.CABLE.get()));

    public static void init() {}

    private ModFacadeEntities() {}
}
