package com.atomcraft.decor;

import com.atomcraft.registry.ModBlocks;
import com.atomcraft.registry.ModItems;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

/** Blocos de construção para as estruturas (laboratório). */
public final class ModDecor {

    public static final DeferredBlock<Block> LABORATORY_TILE = ModBlocks.BLOCKS.registerSimpleBlock("laboratory_tile",
            properties -> properties.mapColor(MapColor.QUARTZ).strength(1.5f, 6f).sound(SoundType.STONE).requiresCorrectToolForDrops());

    /** Ladrilho iluminado: emite luz 15, brilha (camada com luz máxima) e conecta a textura com os vizinhos iguais. */
    public static final DeferredBlock<ConnectedBlock> LABORATORY_ILLUMINATED_TILE = ModBlocks.BLOCKS.registerBlock("laboratory_illuminated_tile",
            ConnectedBlock::new,
            properties -> properties.mapColor(MapColor.DIAMOND).strength(1.5f, 6f).sound(SoundType.GLASS)
                    .lightLevel(state -> 15).requiresCorrectToolForDrops());

    public static final DeferredItem<BlockItem> LABORATORY_TILE_ITEM = ModItems.ITEMS.registerSimpleBlockItem(LABORATORY_TILE);
    public static final DeferredItem<BlockItem> LABORATORY_ILLUMINATED_TILE_ITEM = ModItems.ITEMS.registerSimpleBlockItem(LABORATORY_ILLUMINATED_TILE);

    public static final List<DeferredItem<BlockItem>> TAB_ORDER = List.of(LABORATORY_TILE_ITEM, LABORATORY_ILLUMINATED_TILE_ITEM);

    public static void init() {}

    private ModDecor() {}
}
