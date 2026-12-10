package com.atomcraft.organic;

import com.atomcraft.registry.ModBlockEntities;
import com.atomcraft.registry.ModBlocks;
import com.atomcraft.registry.ModItems;
import com.atomcraft.registry.ModMenus;
import com.atomcraft.synthesis.SchematicItem;
import com.atomcraft.upgrade.UpgradeChipItem;
import com.atomcraft.upgrade.UpgradeType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Reconstrutor Orgânico, Scanner Biológico e o chip de simulação. */
public final class ModOrganic {

    public static final DeferredBlock<OrganicReconstructorBlock> RECONSTRUCTOR = ModBlocks.BLOCKS.registerBlock("organic_reconstructor",
            OrganicReconstructorBlock::new, ModBlocks::machine);

    public static final DeferredItem<BlockItem> RECONSTRUCTOR_ITEM = ModItems.ITEMS.registerSimpleBlockItem(RECONSTRUCTOR);

    public static final DeferredItem<BioScannerItem> BIO_SCANNER = ModItems.ITEMS.registerItem("bio_scanner",
            BioScannerItem::new, properties -> properties.stacksTo(1).rarity(Rarity.UNCOMMON));

    public static final DeferredItem<UpgradeChipItem> SIMULATION_UPGRADE = ModItems.ITEMS.registerItem("simulation_upgrade",
            properties -> new UpgradeChipItem(properties, UpgradeType.SIMULATION), properties -> properties.stacksTo(1).rarity(Rarity.EPIC));

    public static final DeferredItem<SchematicItem> SIMULATION_UPGRADE_SCHEMATIC = ModItems.ITEMS.registerItem("simulation_upgrade_schematic",
            properties -> new SchematicItem(properties, SIMULATION_UPGRADE), properties -> properties.stacksTo(1).rarity(Rarity.EPIC));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OrganicReconstructorBlockEntity>> RECONSTRUCTOR_ENTITY =
            ModBlockEntities.BLOCK_ENTITIES.register("organic_reconstructor",
                    () -> new BlockEntityType<>(OrganicReconstructorBlockEntity::new, RECONSTRUCTOR.get()));

    public static final DeferredHolder<MenuType<?>, MenuType<OrganicReconstructorMenu>> RECONSTRUCTOR_MENU =
            ModMenus.MENUS.register("organic_reconstructor", () -> IMenuTypeExtension.create(OrganicReconstructorMenu::client));

    public static void init() {}

    private ModOrganic() {}
}
