package com.atomcraft.decor;

import com.atomcraft.registry.ModBlocks;
import com.atomcraft.registry.ModItems;
import com.atomcraft.registry.ModBlockEntities;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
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

    public static final DeferredBlock<SlabBlock> LABORATORY_TILE_SLAB = ModBlocks.BLOCKS.registerBlock("laboratory_tile_slab", SlabBlock::new,
            ModDecor::tile);
    public static final DeferredBlock<StairBlock> LABORATORY_TILE_STAIRS = ModBlocks.BLOCKS.registerBlock("laboratory_tile_stairs",
            properties -> new StairBlock(LABORATORY_TILE.get().defaultBlockState(), properties), ModDecor::tile);
    public static final DeferredBlock<Block> LABORATORY_STRUT_BLOCK = ModBlocks.BLOCKS.registerSimpleBlock("laboratory_strut_block",
            properties -> properties.mapColor(MapColor.METAL).strength(3f, 6f).sound(SoundType.METAL).requiresCorrectToolForDrops());
    /** Cache de Laboratório: baú das estruturas, com tabela de loot. */
    public static final DeferredBlock<LaboratoryCacheBlock> LABORATORY_CACHE = ModBlocks.BLOCKS.registerBlock("laboratory_cache",
            LaboratoryCacheBlock::new,
            properties -> properties.mapColor(MapColor.METAL).strength(2.5f, 6f).sound(SoundType.METAL).noOcclusion());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LaboratoryCacheBlockEntity>> LABORATORY_CACHE_ENTITY =
            ModBlockEntities.BLOCK_ENTITIES.register("laboratory_cache",
                    () -> new BlockEntityType<>(LaboratoryCacheBlockEntity::new, LABORATORY_CACHE.get()));

    /** Ladrilho iluminado: emite luz 15, brilha (camada com luz máxima) e conecta a textura com os vizinhos iguais. */
    public static final DeferredBlock<ConnectedBlock> LABORATORY_ILLUMINATED_TILE = ModBlocks.BLOCKS.registerBlock("laboratory_illuminated_tile",
            ConnectedBlock::new,
            properties -> properties.mapColor(MapColor.DIAMOND).strength(1.5f, 6f).sound(SoundType.GLASS)
                    .lightLevel(state -> 15).requiresCorrectToolForDrops());

    public static final DeferredItem<BlockItem> LABORATORY_TILE_ITEM = ModItems.ITEMS.registerSimpleBlockItem(LABORATORY_TILE);
    public static final DeferredItem<BlockItem> LABORATORY_TILE_SLAB_ITEM = ModItems.ITEMS.registerSimpleBlockItem(LABORATORY_TILE_SLAB);
    public static final DeferredItem<BlockItem> LABORATORY_TILE_STAIRS_ITEM = ModItems.ITEMS.registerSimpleBlockItem(LABORATORY_TILE_STAIRS);
    public static final DeferredItem<BlockItem> LABORATORY_ILLUMINATED_TILE_ITEM = ModItems.ITEMS.registerSimpleBlockItem(LABORATORY_ILLUMINATED_TILE);
    public static final DeferredItem<BlockItem> LABORATORY_STRUT_BLOCK_ITEM = ModItems.ITEMS.registerSimpleBlockItem(LABORATORY_STRUT_BLOCK);
    public static final DeferredItem<BlockItem> LABORATORY_CACHE_ITEM = ModItems.ITEMS.registerSimpleBlockItem(LABORATORY_CACHE);

    public static final List<DeferredItem<BlockItem>> TAB_ORDER = List.of(LABORATORY_TILE_ITEM, LABORATORY_TILE_SLAB_ITEM,
            LABORATORY_TILE_STAIRS_ITEM, LABORATORY_ILLUMINATED_TILE_ITEM, LABORATORY_STRUT_BLOCK_ITEM, LABORATORY_CACHE_ITEM);

    private static Block.Properties tile(Block.Properties properties) {
        return properties.mapColor(MapColor.QUARTZ).strength(1.5f, 6f).sound(SoundType.STONE).requiresCorrectToolForDrops();
    }

    public static void init() {}

    private ModDecor() {}
}
