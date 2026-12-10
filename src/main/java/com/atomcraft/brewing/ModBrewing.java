package com.atomcraft.brewing;

import com.atomcraft.registry.ModBlockEntities;
import com.atomcraft.registry.ModBlocks;
import com.atomcraft.registry.ModItems;
import com.atomcraft.registry.ModMenus;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Máquina de Poções: bloco, item, block entity e menu. */
public final class ModBrewing {

    public static final DeferredBlock<BrewingMachineBlock> BREWING_MACHINE = ModBlocks.BLOCKS.registerBlock("brewing_machine",
            BrewingMachineBlock::new, ModBlocks::machine);

    public static final DeferredItem<BlockItem> BREWING_MACHINE_ITEM = ModItems.ITEMS.registerSimpleBlockItem(BREWING_MACHINE);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BrewingMachineBlockEntity>> BREWING_MACHINE_ENTITY =
            ModBlockEntities.BLOCK_ENTITIES.register("brewing_machine",
                    () -> new BlockEntityType<>(BrewingMachineBlockEntity::new, BREWING_MACHINE.get()));

    public static final DeferredHolder<MenuType<?>, MenuType<BrewingMachineMenu>> BREWING_MACHINE_MENU =
            ModMenus.MENUS.register("brewing_machine", () -> IMenuTypeExtension.create(BrewingMachineMenu::client));

    public static void init() {}

    private ModBrewing() {}
}
