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

    private static String describe(KeyCounter counter) {
        StringBuilder text = new StringBuilder();
        for (var entry : counter) text.append(entry.getKey()).append('=').append(entry.getLongValue()).append(' ');
        return text.toString().trim();
    }

    private static int stage, wait;
    private static java.util.concurrent.@org.jspecify.annotations.Nullable Future<appeng.api.networking.crafting.ICraftingPlan> plan;

    /**
     * De ponta a ponta, com ticks: Drive + Forja de Ligas na rede atômica, Interface ME Atômica, célula de energia
     * criativa e um armazenamento de crafting de 1k do AE2. Pede uma liga ao AE2 e espera a Forja fazer e a interface
     * devolver o item para o ME.
     */
    public static void endToEnd(net.minecraft.server.MinecraftServer server, UUID tester, BiConsumer<Boolean, String> check, Runnable done) {
        ServerLevel level = server.overworld();
        BlockPos drivePos = new BlockPos(44, 120, 36);
        BlockPos interfacePos = drivePos.west(), cellPos = interfacePos.west(), cpuPos = cellPos.north();
        BlockPos forgePos = drivePos.east();
        var recipe = com.atomcraft.alloy.AlloyRecipes.all().isEmpty() ? null : com.atomcraft.alloy.AlloyRecipes.all().getFirst();
        var cellBlock = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getOptional(net.minecraft.resources.Identifier.fromNamespaceAndPath("ae2", "creative_energy_cell"));
        var cpuBlock = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getOptional(net.minecraft.resources.Identifier.fromNamespaceAndPath("ae2", "1k_crafting_storage"));
        if (recipe == null || cellBlock.isEmpty() || cpuBlock.isEmpty()) {
            check.accept(false, "AE2 ponta a ponta: sem receita de liga ou blocos do AE2");
            done.run();
            return;
        }
        level.getChunk(drivePos);
        // Sem jogador por perto os blocos não "tickam": força o chunk durante o teste
        net.minecraft.world.level.ChunkPos chunk = net.minecraft.world.level.ChunkPos.containing(drivePos);
        level.setChunkForced(chunk.x(), chunk.z(), true);
        level.setBlock(drivePos, ModBlocks.DRIVE.get().defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(forgePos, ModBlocks.ALLOY_FORGE.get().defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(interfacePos, Ae2Content.INTERFACE.get().defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(cellPos, cellBlock.get().defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(cpuPos, cpuBlock.get().defaultBlockState(), Block.UPDATE_ALL);
        ((com.atomcraft.block.entity.DriveBlockEntity) level.getBlockEntity(drivePos)).disks().set(0, ItemResource.of(ModItems.DISK_64K.get()), 1);
        var forge = (com.atomcraft.block.entity.AlloyForgeBlockEntity) level.getBlockEntity(forgePos);
        forge.energy().set(forge.energy().getCapacityAsInt());
        var be = (MeAtomicInterfaceBlockEntity) level.getBlockEntity(interfacePos);
        be.setOwner(tester);
        ElementNetwork.scan(level, drivePos).insert(recipe.elements(), 3);
        appeng.api.stacks.AEItemKey wanted = appeng.api.stacks.AEItemKey.of(recipe.result());
        stage = 0;
        wait = 0;
        plan = null;
        java.util.function.Consumer<net.neoforged.neoforge.event.tick.ServerTickEvent.Post>[] listener = new java.util.function.Consumer[1];
        listener[0] = event -> {
            wait++;
            boolean finished = false;
            try {
                var grid = be.managedNode().getGrid();
                switch (stage) {
                    case 0 -> {
                        if (wait < 80) return;
                        var gridNode = be.managedNode().getNode();
                        check.accept(be.managedNode().isActive(), "AE2 ponta a ponta: interface ativa na rede ME (nó " + (gridNode != null)
                                + ", pronto " + be.managedNode().isReady() + ", energia " + be.managedNode().isPowered()
                                + ", online " + be.managedNode().isOnline() + ", iniciou " + be.managedNode().hasGridBooted()
                                + ", rede " + (grid == null ? "-" : grid.size()) + ", lados " + (gridNode == null ? "-" : gridNode.getConnectedSides())
                                + ", célula " + level.getBlockState(cellPos).getBlock() + ", hostCélula " + (appeng.api.networking.GridHelper.getNodeHost(level, cellPos) != null)
                                + ", hostInterface " + (appeng.api.networking.GridHelper.getNodeHost(level, interfacePos) != null) + ")");
                        check.accept(grid != null && grid.getStorageService().getCachedInventory().get(
                                        ElementKey.of(recipe.elements().elements().keySet().iterator().next())) > 0,
                                "AE2 ponta a ponta: elementos aparecem no inventário da rede ME");
                        boolean craftable = grid != null && grid.getCraftingService().isCraftable(wanted);
                        check.accept(craftable, "AE2 ponta a ponta: " + wanted.getId() + " aparece como fabricável");
                        if (!craftable) {
                            finished = true;
                            return;
                        }
                        // Quem pede precisa estar na rede (como um terminal), senão o AE2 nem olha as receitas
                        var requester = new appeng.api.networking.crafting.ICraftingSimulationRequester() {
                            @Override
                            public IActionSource getActionSource() {
                                return IActionSource.ofMachine(be);
                            }

                            @Override
                            public appeng.api.networking.IGridNode getGridNode() {
                                return be.managedNode().getNode();
                            }
                        };
                        plan = grid.getCraftingService().beginCraftingCalculation(level, requester, wanted, recipe.count(),
                                appeng.api.networking.crafting.CalculationStrategy.REPORT_MISSING_ITEMS);
                        stage = 1;
                    }
                    case 1 -> {
                        if (plan == null || !plan.isDone()) {
                            if (wait > 600) {
                                check.accept(false, "AE2 ponta a ponta: cálculo do pedido não terminou");
                                finished = true;
                            }
                            return;
                        }
                        var result = plan.get();
                        check.accept(result.missingItems().isEmpty(), "AE2 ponta a ponta: pedido calculado sem faltar nada (falta " + describe(result.missingItems()) + "; usa " + describe(result.usedItems())
                                        + "; rede " + describe(grid.getStorageService().getCachedInventory()) + "; receita " + recipe.elements().formula() + ")");
                        var submit = grid.getCraftingService().submitJob(result, null, null, true, IActionSource.ofMachine(be));
                        check.accept(submit.successful(), "AE2 ponta a ponta: pedido enviado (" + submit.errorCode() + ")");
                        if (!submit.successful()) {
                            finished = true;
                            return;
                        }
                        stage = 2;
                        wait = 0;
                    }
                    default -> {
                        if (wait % 100 == 0) {
                            AtomCraft.LOGGER.info("AtomCraft SELFTEST progresso AE2: tick {} pedidos {} pendentes {} forja {} {}x{} cpu {} interface: {}", wait,
                                    be.pushedCount(), be.pendingJobs(), forge.selected(), forge.output().getResource(0), forge.output().getAmountAsInt(0),
                                    grid.getCraftingService().getCpus().stream().map(cpu -> cpu.isBusy() + "/" + cpu.getJobStatus()).toList(), be.debug());
                        }
                        // Sem disco no AE2 e sem quem pediu (terminal), o item pronto vai para a CPU, que encerra o pedido;
                        // o ME não tem onde guardar, então ele fica na Forja (que para de produzir).
                        boolean cpusIdle = grid.getCraftingService().getCpus().stream().noneMatch(cpu -> cpu.isBusy());
                        if (be.pushedCount() > 0 && be.deliverTries() > 0 && cpusIdle && forge.selected() == null) {
                            check.accept(true, "AE2 ponta a ponta: a Forja fez a liga, a CPU do AE2 recebeu e encerrou o pedido ("
                                    + be.pushedCount() + " pedido, " + be.debug() + ")");
                            finished = true;
                        } else if (wait > 800) {
                            check.accept(false, "AE2 ponta a ponta: a liga não voltou (pedidos " + be.pushedCount() + ", pendentes " + be.pendingJobs()
                                    + ", forja " + forge.selected() + ")");
                            finished = true;
                        }
                    }
                }
            } catch (Exception e) {
                check.accept(false, "AE2 ponta a ponta: exceção " + e);
                finished = true;
            } finally {
                if (finished) {
                    stage = 99;
                    level.setChunkForced(chunk.x(), chunk.z(), false);
                    done.run();
                }
            }
        };
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.tick.ServerTickEvent.Post.class, event -> {
            if (stage != 99) listener[0].accept(event);
        });
    }
}
