package com.atomcraft.restoration;

import com.atomcraft.AtomCraft;
import com.atomcraft.registry.ModBlockEntities;
import com.atomcraft.registry.ModBlocks;
import com.atomcraft.registry.ModItems;
import com.atomcraft.registry.ModMenus;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/** Cápsula de Restauração: bloco, item, block entity, menu e o vínculo guardado no jogador. */
public final class ModRestoration {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, AtomCraft.MOD_ID);

    /** Cápsula vinculada ao jogador; continua depois da morte. */
    public static final Supplier<AttachmentType<PodLink>> POD_LINK = ATTACHMENTS.register("pod_link",
            () -> AttachmentType.builder(() -> PodLink.NONE).serialize(PodLink.CODEC, link -> !link.isEmpty()).copyOnDeath().build());

    public static final DeferredBlock<RestorationPodBlock> POD = ModBlocks.BLOCKS.registerBlock("restoration_pod", RestorationPodBlock::new,
            properties -> properties.mapColor(MapColor.METAL).strength(4f, 8f).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion());

    /** Item mostra o modelo GeckoLib da cápsula (tamanhos em models/item/restoration_pod.json). */
    public static final DeferredItem<com.atomcraft.block.TallMachineItem> POD_ITEM = ModItems.ITEMS.registerItem("restoration_pod",
            properties -> new com.atomcraft.block.TallMachineItem(POD.get(), properties, "restoration_pod", "animation.restoration_pod.idle"),
            properties -> properties.useBlockDescriptionPrefix().rarity(Rarity.RARE));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RestorationPodBlockEntity>> POD_ENTITY =
            ModBlockEntities.BLOCK_ENTITIES.register("restoration_pod", () -> new BlockEntityType<>(RestorationPodBlockEntity::new, POD.get()));

    public static final DeferredHolder<MenuType<?>, MenuType<RestorationPodMenu>> POD_MENU =
            ModMenus.MENUS.register("restoration_pod", () -> IMenuTypeExtension.create(RestorationPodMenu::client));

    public static void init() {}

    private ModRestoration() {}
}
