package com.atomcraft.fishing;

import com.atomcraft.AtomCraft;
import com.atomcraft.registry.ModBlockEntities;
import com.atomcraft.registry.ModBlocks;
import com.atomcraft.registry.ModItems;
import com.atomcraft.registry.ModMenus;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Máquina de Pesca: bloco, item, block entity, menu e a tag das iscas. */
public final class ModFishing {

    /** Iscas aceitas no slot de isca (datapacks e outros mods podem acrescentar). */
    public static final TagKey<Item> BAIT = TagKey.create(Registries.ITEM, AtomCraft.id("fishing_bait"));

    public static final DeferredBlock<FishingMachineBlock> FISHING_MACHINE = ModBlocks.BLOCKS.registerBlock("fishing_machine",
            FishingMachineBlock::new, ModBlocks::machine);

    public static final DeferredItem<BlockItem> FISHING_MACHINE_ITEM = ModItems.ITEMS.registerSimpleBlockItem(FISHING_MACHINE);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FishingMachineBlockEntity>> FISHING_MACHINE_ENTITY =
            ModBlockEntities.BLOCK_ENTITIES.register("fishing_machine",
                    () -> new BlockEntityType<>(FishingMachineBlockEntity::new, FISHING_MACHINE.get()));

    public static final DeferredHolder<MenuType<?>, MenuType<FishingMachineMenu>> FISHING_MACHINE_MENU =
            ModMenus.MENUS.register("fishing_machine", () -> IMenuTypeExtension.create(FishingMachineMenu::client));

    public static void init() {}

    private ModFishing() {}
}
