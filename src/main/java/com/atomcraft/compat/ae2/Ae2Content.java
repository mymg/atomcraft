package com.atomcraft.compat.ae2;

import appeng.api.AECapabilities;
import appeng.api.stacks.AEKeyType;
import appeng.api.stacks.AEKeyTypes;
import com.atomcraft.registry.ModBlockEntities;
import com.atomcraft.registry.ModBlocks;
import com.atomcraft.registry.ModItems;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.RegisterEvent;

/** Conteúdo da integração com o Applied Energistics 2 (só carregado com o AE2 instalado). */
public final class Ae2Content {

    public static final DeferredBlock<MeAtomicInterfaceBlock> INTERFACE = ModBlocks.BLOCKS.registerBlock("me_atomic_interface",
            MeAtomicInterfaceBlock::new, properties -> properties.strength(2.2f, 11f).sound(SoundType.METAL).requiresCorrectToolForDrops());

    public static final DeferredItem<BlockItem> INTERFACE_ITEM = ModItems.ITEMS.registerSimpleBlockItem(INTERFACE);

    public static final DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>, BlockEntityType<MeAtomicInterfaceBlockEntity>> INTERFACE_ENTITY =
            ModBlockEntities.BLOCK_ENTITIES.register("me_atomic_interface",
                    () -> new BlockEntityType<>(MeAtomicInterfaceBlockEntity::new, INTERFACE.get()));

    private Ae2Content() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(Ae2Content::register);
        modBus.addListener(Ae2Content::capabilities);
    }

    private static void register(RegisterEvent event) {
        if (event.getRegistryKey().equals(AEKeyType.REGISTRY_KEY)) AEKeyTypes.register(ElementKeyType.TYPE);
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, INTERFACE_ENTITY.get(), (be, context) -> be);
    }
}
