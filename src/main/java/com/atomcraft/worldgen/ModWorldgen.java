package com.atomcraft.worldgen;

import com.atomcraft.AtomCraft;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Tipos de worldgen do mod (processadores de estrutura). */
public final class ModWorldgen {

    public static final DeferredRegister<MapCodec<? extends StructureProcessor>> PROCESSORS =
            DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, AtomCraft.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends StructureProcessor>, MapCodec<RareCacheProcessor>> RARE_CACHE =
            PROCESSORS.register("rare_cache", () -> RareCacheProcessor.CODEC);

    private ModWorldgen() {}
}
