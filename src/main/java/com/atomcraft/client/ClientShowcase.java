package com.atomcraft.client;

import net.minecraft.core.BlockPos;

import com.atomcraft.AtomCraft;
import com.atomcraft.client.screen.AnalyzerScreen;
import com.atomcraft.client.screen.AtomizerScreen;
import com.atomcraft.client.screen.GeneratorScreen;
import com.atomcraft.client.screen.MachineScreen;
import com.atomcraft.client.screen.SynthesizerScreen;
import com.atomcraft.client.screen.ReplicatorScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jspecify.annotations.Nullable;

/**
 * Lado cliente do modo vitrine do CI: quando uma interface do mod está aberta e
 * estável, avisa no log para o CI capturar a tela virtual.
 */
final class ClientShowcase {

    private static @Nullable Screen current;
    private static int ticks;
    private static int screensSeen;
    private static BlockPos highlighted;
    private static int idleTicks, jeiTicks, afterJeiTicks;
    private static boolean worldCaptured, machinesCaptured;

    private ClientShowcase() {}

    static void register() {
        if (System.getenv("ATOMCRAFT_SHOWCASE") == null) return;
        NeoForge.EVENT_BUS.addListener(ClientShowcase::onTick);
    }

    private static void onTick(ClientTickEvent.Post event) {
        Screen screen = Minecraft.getInstance().gui.screen();
        if (machinesCaptured && jeiTicks < 700) {
            // Por último, as abas do AtomCraft no JEI (se o JEI estiver instalado)
            jeiTicks++;
            String[] categories = {"alloy_forge", "atomizer", "combustion_fuel", "synthesizer"};
            for (int i = 0; i < categories.length; i++) {
                if (jeiTicks == 20 + i * 70) com.atomcraft.compat.JeiBridge.showCategory.accept(categories[i]);
                if (jeiTicks == 70 + i * 70 && screen != null) AtomCraft.LOGGER.info("AtomCraft SHOWCASE capture jei_{}", categories[i]);
            }
            if (jeiTicks == 300) com.atomcraft.compat.JeiBridge.showCategory.accept("element:H");
            if (jeiTicks == 350 && screen != null) AtomCraft.LOGGER.info("AtomCraft SHOWCASE capture jei_element_hydrogen");
            if (jeiTicks == 380 && screen != null) Minecraft.getInstance().gui.setScreen(null);
            // Manual Atômico (GuideME): página inicial e a do Atomizador
            if (jeiTicks == 400) com.atomcraft.compat.GuideMe.open(Minecraft.getInstance().player, "index.md");
            if (jeiTicks == 460 && screen != null) AtomCraft.LOGGER.info("AtomCraft SHOWCASE capture guide_index");
            if (jeiTicks == 480) com.atomcraft.compat.GuideMe.open(Minecraft.getInstance().player, "multiblocks/fusion-reactor.md");
            if (jeiTicks == 540 && screen != null) AtomCraft.LOGGER.info("AtomCraft SHOWCASE capture guide_fusion_reactor");
            if (jeiTicks == 560) com.atomcraft.compat.GuideMe.open(Minecraft.getInstance().player, "production/organic-reconstructor.md");
            if (jeiTicks == 620 && screen != null) AtomCraft.LOGGER.info("AtomCraft SHOWCASE capture guide_organic_reconstructor");
            if (jeiTicks == 690 && screen != null) Minecraft.getInstance().gui.setScreen(null);
            return;
        }
        if (machinesCaptured && afterJeiTicks == 0) Minecraft.getInstance().options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
        if (machinesCaptured && ++afterJeiTicks == 160) {
            // Depois do JEI: dentro do Laboratório de Pesquisa do Nether (o servidor já levou a câmera para lá)
            AtomCraft.LOGGER.info("AtomCraft SHOWCASE capture world_research_lab");
        }
        if (screen == null && screensSeen >= 17 && !machinesCaptured) {
            // Depois das interfaces, o servidor fecha o menu e posiciona a câmera nas máquinas e depois no reator.
            idleTicks++;
            if (idleTicks == 60 && !worldCaptured) {
                // Destaque (Terminal de Elementos) na máquina mais perto do centro da tela
                var mc = Minecraft.getInstance();
                BlockPos center = mc.player.blockPosition(), best = null;
                var eye = mc.player.getEyePosition();
                var look = mc.player.getLookAngle();
                double bestScore = -2;
                for (BlockPos pos : BlockPos.betweenClosed(center.offset(-10, -4, -10), center.offset(10, 4, 10))) {
                    if (!(mc.level.getBlockEntity(pos) instanceof com.atomcraft.block.entity.MachineBlockEntity)) continue;
                    var to = new net.minecraft.world.phys.Vec3(pos.getX() + 0.5 - eye.x, pos.getY() + 0.5 - eye.y, pos.getZ() + 0.5 - eye.z);
                    double score = to.normalize().dot(look);
                    if (to.length() > 2.5 && score > bestScore) {
                        bestScore = score;
                        best = pos.immutable();
                    }
                }
                if (best != null) {
                    highlighted = best;
                    com.atomcraft.client.MachineHighlight.toggle(best, mc.level.getBlockState(best).getBlock().getName());
                    AtomCraft.LOGGER.info("AtomCraft SHOWCASE destaque em {}: {}", best, com.atomcraft.client.MachineHighlight.isHighlighted(best));
                }
            }
            if (idleTicks == 95 && highlighted != null) AtomCraft.LOGGER.info("AtomCraft SHOWCASE destaque: {}", com.atomcraft.client.MachineHighlight.debug(highlighted));
            if (idleTicks == 110 && highlighted != null && com.atomcraft.client.MachineHighlight.isHighlighted(highlighted)) {
                com.atomcraft.client.MachineHighlight.toggle(highlighted, net.minecraft.network.chat.Component.empty());
            }
            if (idleTicks == 100 && !worldCaptured) {
                worldCaptured = true;
                AtomCraft.LOGGER.info("AtomCraft SHOWCASE capture world_drive_analyzer");
            }
            if (idleTicks == 480) AtomCraft.LOGGER.info("AtomCraft SHOWCASE capture world_fusion_reactor");
            if (idleTicks == 620) {
                // Liga a prévia (blocos fantasma) dos controladores incompletos perto da câmera
                var mc = Minecraft.getInstance();
                BlockPos center = mc.player.blockPosition();
                for (BlockPos pos : BlockPos.betweenClosed(center.offset(-20, -6, -20), center.offset(20, 6, 20))) {
                    var state = mc.level.getBlockState(pos);
                    if (state.getBlock() instanceof com.atomcraft.block.QuantumReplicatorBlock
                            && !state.getValue(com.atomcraft.block.QuantumReplicatorBlock.FORMED) && !FusionPreview.isShowing(pos)) {
                        FusionPreview.toggle(pos.immutable());
                    }
                }
            }
            if (idleTicks == 720) AtomCraft.LOGGER.info("AtomCraft SHOWCASE capture world_structures");
            if (idleTicks == 1060) AtomCraft.LOGGER.info("AtomCraft SHOWCASE capture world_fluids");
            // Primeiro de frente (Óculos Analisadores na cabeça), depois de costas (jetpack no Curios)
            if (idleTicks == 1130) Minecraft.getInstance().options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT);
            if (idleTicks == 1150) AtomCraft.LOGGER.info("AtomCraft SHOWCASE capture world_glasses");
            if (idleTicks == 1200) Minecraft.getInstance().options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
            if (idleTicks == 1300) Minecraft.getInstance().options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
            if (idleTicks == 1270) {
                machinesCaptured = true;
                AtomCraft.LOGGER.info("AtomCraft SHOWCASE capture world_armor");
            }
            return;
        }
        if (screen instanceof com.atomcraft.client.screen.ElectricAnvilScreen) {
            // Bigorna Elétrica (não é uma MachineScreen): print 25 ticks depois de abrir
            idleTicks = 0;
            if (screen != current) {
                current = screen;
                ticks = 0;
                screensSeen++;
                return;
            }
            if (++ticks == 25) AtomCraft.LOGGER.info("AtomCraft SHOWCASE capture electric_anvil");
            return;
        }
        if (!(screen instanceof MachineScreen<?>)) return;
        idleTicks = 0;
        if (screen != current) {
            current = screen;
            ticks = 0;
            screensSeen++;
            AtomCraft.LOGGER.info("AtomCraft SHOWCASE tela {}: {}", screensSeen, screen.getClass().getSimpleName());
            if (screen instanceof ReplicatorScreen replicator) replicator.showcaseSelect(Items.IRON_INGOT);
            if (screen instanceof com.atomcraft.client.screen.TerminalScreen terminal) terminal.showcaseSelect(com.atomcraft.chemistry.ChemicalElement.CARBON);
            // Mostra os painéis laterais em algumas máquinas.
            MachineScreen<?> machine = (MachineScreen<?>) screen;
            boolean fusion = screen instanceof GeneratorScreen && machine.getMenu().getType() == com.atomcraft.registry.ModMenus.FUSION_REACTOR.get();
            machine.showcasePanel(screen instanceof AtomizerScreen || screen instanceof SynthesizerScreen || fusion
                    ? MachineScreen.SidePanel.UPGRADES
                    : screen instanceof AnalyzerScreen ? MachineScreen.SidePanel.INFO
                    : screen instanceof ReplicatorScreen || screen instanceof com.atomcraft.client.screen.OrganicReconstructorScreen
                    ? MachineScreen.SidePanel.EXTRA : MachineScreen.SidePanel.NONE);
            return;
        }
        if (screen instanceof com.atomcraft.client.screen.TerminalScreen terminal) {
            // Terminal: primeiro a tabela (com a reserva do carbono), depois a aba de máquinas
            if (ticks == 100) terminal.showcaseMachines();
            if (ticks == 140) AtomCraft.LOGGER.info("AtomCraft SHOWCASE capture terminal_machines");
        }
        if (screen instanceof com.atomcraft.client.screen.TeleporterScreen teleporter && ticks == 12) teleporter.showcaseSelectFirst();
        if (++ticks == 25) {
            var key = BuiltInRegistries.MENU.getKey(((MachineScreen<?>) screen).getMenu().getType());
            String name = key == null ? "unknown" : key.getPath();
            if (screen instanceof com.atomcraft.client.screen.EnergyCellScreen cellScreen
                    && cellScreen.getMenu().tier() == com.atomcraft.energy.CellTier.MATRIX) {
                name = "energy_matrix";
            }
            if (screen instanceof ReplicatorScreen replicatorScreen
                    && replicatorScreen.getMenu().tier() != com.atomcraft.replication.ReplicatorTier.BASIC) {
                name = replicatorScreen.getMenu().tier().name().toLowerCase() + "_replicator";
            }
            AtomCraft.LOGGER.info("AtomCraft SHOWCASE capture {}", name);
        }
    }
}
