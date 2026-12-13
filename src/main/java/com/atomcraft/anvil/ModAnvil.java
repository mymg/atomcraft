package com.atomcraft.anvil;

import com.atomcraft.registry.ModBlocks;
import com.atomcraft.registry.ModItems;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.ArrayList;
import java.util.List;

/** Bigorna Elétrica e os módulos dela. */
public final class ModAnvil {

    public static final DeferredBlock<ElectricAnvilBlock> ELECTRIC_ANVIL =
            ModBlocks.BLOCKS.registerBlock("electric_anvil", ElectricAnvilBlock::new, ModBlocks::machine);
    public static final DeferredItem<BlockItem> ELECTRIC_ANVIL_ITEM = ModItems.ITEMS.registerSimpleBlockItem(ELECTRIC_ANVIL,
            properties -> properties.rarity(Rarity.UNCOMMON));

    /** Itens na ordem da aba do criativo (bigorna e depois os módulos). */
    public static final List<DeferredItem<? extends Item>> TAB_ORDER = new ArrayList<>();

    private static final java.util.Map<String, DeferredItem<AnvilModuleItem>> MODULES = new java.util.HashMap<>();

    /** Item do módulo (tier 1 para os que só têm um nível). */
    public static DeferredItem<AnvilModuleItem> module(AnvilModule type, int tier) {
        return MODULES.get(type.itemId(tier));
    }

    static {
        TAB_ORDER.add(ELECTRIC_ANVIL_ITEM);
        for (AnvilModule type : AnvilModule.values()) {
            for (int tier = 1; tier <= type.maxTier(); tier++) {
                int t = tier;
                DeferredItem<AnvilModuleItem> item = ModItems.ITEMS.registerItem(type.itemId(tier), properties -> new AnvilModuleItem(properties, type, t),
                        properties -> properties.stacksTo(1).rarity(t >= 3 ? Rarity.EPIC : t == 2 ? Rarity.RARE : Rarity.UNCOMMON));
                MODULES.put(type.itemId(tier), item);
                TAB_ORDER.add(item);
            }
        }
    }

    private static final java.util.Map<UniqueEnchantments, DeferredItem<UniqueCoreItem>> CORES = new java.util.EnumMap<>(UniqueEnchantments.class);

    /** Núcleo de Encantamento Único de cada encantamento. */
    public static DeferredItem<UniqueCoreItem> core(UniqueEnchantments enchantment) {
        return CORES.get(enchantment);
    }

    static {
        for (UniqueEnchantments enchantment : UniqueEnchantments.values()) {
            DeferredItem<UniqueCoreItem> item = ModItems.ITEMS.registerItem(enchantment.id() + "_core", properties -> new UniqueCoreItem(properties, enchantment),
                    properties -> properties.stacksTo(16).rarity(Rarity.EPIC));
            CORES.put(enchantment, item);
            TAB_ORDER.add(item);
        }
    }

    public static void init() {}

    private ModAnvil() {}
}
