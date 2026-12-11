package com.atomcraft.compat.ae2;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKeyTypes;
import appeng.api.stacks.KeyCounter;
import com.atomcraft.AtomCraft;
import com.atomcraft.chemistry.ChemicalElement;
import com.atomcraft.chemistry.Composition;
import com.atomcraft.registry.ModBlocks;
import com.atomcraft.registry.ModItems;
import com.atomcraft.storage.ElementNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;

/** Autoteste da integração com o AE2 (só roda com o AE2 instalado). */
public final class Ae2SelfTest {

    private Ae2SelfTest() {}

    public static void run(ServerLevel level, UUID tester, BiConsumer<Boolean, String> check) {
        check.accept(AEKeyTypes.get(AtomCraft.id("element")) == ElementKeyType.TYPE, "AE2: tipo de recurso Elementos registrado");

        BlockPos drivePos = new BlockPos(36, 120, 36);
        level.getChunk(drivePos);
        level.setBlock(drivePos, ModBlocks.DRIVE.get().defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(drivePos.west(), Ae2Content.INTERFACE.get().defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(drivePos.east(), ModBlocks.ALLOY_FORGE.get().defaultBlockState(), Block.UPDATE_ALL);
        ((com.atomcraft.block.entity.DriveBlockEntity) level.getBlockEntity(drivePos)).disks().set(0, ItemResource.of(ModItems.DISK_64K.get()), 1);
        var be = (MeAtomicInterfaceBlockEntity) level.getBlockEntity(drivePos.west());
        be.setOwner(tester);
        ElementNetwork.scan(level, drivePos).insert(new Composition(Map.of(ChemicalElement.HYDROGEN, 500L, ChemicalElement.IRON, 40L)), 1);

        var storage = be.storage();
        KeyCounter stacks = new KeyCounter();
        storage.getAvailableStacks(stacks);
        check.accept(stacks.get(ElementKey.of(ChemicalElement.HYDROGEN)) == 500 && stacks.get(ElementKey.of(ChemicalElement.IRON)) == 40,
                "AE2: elementos da rede aparecem no armazenamento (H " + stacks.get(ElementKey.of(ChemicalElement.HYDROGEN)) + ")");
        long extracted = storage.extract(ElementKey.of(ChemicalElement.IRON), 100, Actionable.MODULATE, IActionSource.empty());
        long inserted = storage.insert(ElementKey.of(ChemicalElement.IRON), 15, Actionable.MODULATE, IActionSource.empty());
        long simulated = storage.extract(ElementKey.of(ChemicalElement.HYDROGEN), 50, Actionable.SIMULATE, IActionSource.empty());
        KeyCounter after = new KeyCounter();
        storage.getAvailableStacks(after);
        check.accept(extracted == 40 && inserted == 15 && simulated == 50 && after.get(ElementKey.of(ChemicalElement.IRON)) == 15
                        && after.get(ElementKey.of(ChemicalElement.HYDROGEN)) == 500,
                "AE2: tirar/pôr elementos pelo ME (tirou " + extracted + ", pôs " + inserted + ")");

        be.refreshPatterns();
        boolean alloy = be.patterns().stream().anyMatch(p -> p instanceof AtomPattern a && a.kind() == AtomPattern.Kind.FORGE);
        check.accept(alloy, "AE2: Forja de Ligas da rede vira receitas (" + be.patterns().size() + ")");

        level.removeBlock(drivePos.east(), false);
        level.removeBlock(drivePos.west(), false);
        level.removeBlock(drivePos, false);
    }
}
