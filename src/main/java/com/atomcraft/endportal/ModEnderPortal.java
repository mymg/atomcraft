package com.atomcraft.endportal;

import com.atomcraft.registry.ModBlockEntities;
import com.atomcraft.registry.ModBlocks;
import com.atomcraft.registry.ModItems;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Moldura Ender Antiga e a Fenda do Fim (o portal aberto por ela). */
public final class ModEnderPortal {

    public static final DeferredBlock<EnderFrameBlock> FRAME = ModBlocks.BLOCKS.registerBlock("ancient_ender_frame", EnderFrameBlock::new,
            properties -> properties.mapColor(MapColor.COLOR_GREEN).strength(5f, 1200f).sound(SoundType.GLASS)
                    .requiresCorrectToolForDrops().lightLevel(state -> 1));
    public static final DeferredItem<BlockItem> FRAME_ITEM = ModItems.ITEMS.registerSimpleBlockItem(FRAME);

    public static final DeferredBlock<EnderRiftBlock> RIFT = ModBlocks.BLOCKS.registerBlock("ender_rift", EnderRiftBlock::new,
            properties -> properties.mapColor(MapColor.COLOR_BLACK).noCollision().lightLevel(state -> 15).strength(-1f, 3_600_000f)
                    .noLootTable().pushReaction(PushReaction.BLOCK));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnderRiftBlockEntity>> RIFT_ENTITY =
            ModBlockEntities.BLOCK_ENTITIES.register("ender_rift", () -> new BlockEntityType<>(EnderRiftBlockEntity::new, RIFT.get()));

    public static void init() {}

    private ModEnderPortal() {}
}
