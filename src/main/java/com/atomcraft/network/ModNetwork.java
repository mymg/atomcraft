package com.atomcraft.network;

import com.atomcraft.registry.ModComponents;
import com.atomcraft.storage.ElementDiskItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import com.atomcraft.block.entity.MachineBlockEntity;
import com.atomcraft.block.entity.ReplicatorBlockEntity;
import com.atomcraft.block.entity.SynthesizerBlockEntity;
import com.atomcraft.menu.BaseMenu;
import net.minecraft.core.BlockPos;
import com.atomcraft.chemistry.AtomicValues;
import com.atomcraft.client.ClientState;
import com.atomcraft.research.ResearchData;
import net.minecraft.server.level.ServerPlayer;
import java.util.List;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetwork {

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(ValuesSyncPayload.TYPE, ValuesSyncPayload.STREAM_CODEC,
                (payload, context) -> {
                    AtomicValues.setClientValues(payload.values());
                    com.atomcraft.compat.JeiBridge.dataChanged();
                });
        registrar.playToClient(ResearchSyncPayload.TYPE, ResearchSyncPayload.STREAM_CODEC,
                (payload, context) -> {
                    // Elemento novo descoberto: o JEI passa a mostrá-lo (sai do "?")
                    ClientState.setPotionEffects(payload.effects());
                    ClientState.setMobs(payload.mobs(), payload.mobCosts());
                    if (ClientState.setResearch(payload.progress(), payload.discovered())) com.atomcraft.compat.JeiBridge.dataChanged();
                });
        registrar.playToClient(AlloySyncPayload.TYPE, AlloySyncPayload.STREAM_CODEC,
                (payload, context) -> {
                    com.atomcraft.alloy.AlloyRecipes.set(payload.recipes());
                    com.atomcraft.compat.JeiBridge.dataChanged();
                });
        registrar.playToClient(NetworkContentsPayload.TYPE, NetworkContentsPayload.STREAM_CODEC,
                (payload, context) -> ClientState.setNetwork(payload.totals(), payload.capacity(), payload.used()));
        registrar.playToClient(TerminalDataPayload.TYPE, TerminalDataPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player().containerMenu instanceof com.atomcraft.menu.TerminalMenu menu && menu.containerId == payload.containerId()) {
                menu.receive(payload);
            }
        });
        registrar.playToServer(TerminalActionPayload.TYPE, TerminalActionPayload.STREAM_CODEC, (payload, context) -> {
            if (!(context.player() instanceof ServerPlayer player) || !inReach(player, payload.terminal())) return;
            if (!(player.level().getBlockEntity(payload.terminal()) instanceof com.atomcraft.block.entity.TerminalBlockEntity terminal)) return;
            if (payload.action() == TerminalActionPayload.RESERVE) {
                var elements = com.atomcraft.chemistry.ChemicalElement.values();
                if (payload.index() >= 0 && payload.index() < elements.length) terminal.setReserve(elements[payload.index()], payload.amount());
            } else if (payload.action() == TerminalActionPayload.PRIORITY) {
                // Só máquinas da mesma rede do terminal
                for (MachineBlockEntity machine : com.atomcraft.storage.ElementNetwork.scan(player.level(), payload.terminal()).machines()) {
                    if (machine.getBlockPos().equals(payload.target())) machine.setPriority(payload.index());
                }
            }
            if (player.containerMenu instanceof com.atomcraft.menu.TerminalMenu menu) menu.resync();
        });
        registrar.playToClient(TeleporterListPayload.TYPE, TeleporterListPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player().containerMenu instanceof com.atomcraft.teleport.TeleporterMenu menu && menu.containerId == payload.containerId()) {
                menu.receive(payload);
            }
        });
        registrar.playToServer(TeleporterActionPayload.TYPE, TeleporterActionPayload.STREAM_CODEC, (payload, context) -> {
            if (!(context.player() instanceof ServerPlayer player) || !inReach(player, payload.pos())) return;
            if (!(player.level().getBlockEntity(payload.pos()) instanceof com.atomcraft.teleport.TeleporterBlockEntity teleporter)) return;
            switch (payload.action()) {
                case TeleporterActionPayload.RENAME -> teleporter.setTeleporterName(payload.text());
                case TeleporterActionPayload.TOGGLE_PUBLIC -> teleporter.setPublic(!teleporter.isPublic());
                case TeleporterActionPayload.TELEPORT -> {
                    net.minecraft.network.chat.Component problem = teleporter.teleport(player, payload.target());
                    if (problem != null) player.sendOverlayMessage(problem.copy().withStyle(net.minecraft.ChatFormatting.RED));
                }
                default -> {}
            }
            if (player.containerMenu instanceof com.atomcraft.teleport.TeleporterMenu menu) menu.resync();
        });
        registrar.playToServer(AnvilRenamePayload.TYPE, AnvilRenamePayload.STREAM_CODEC, (payload, context) -> {
            if (context.player().containerMenu instanceof com.atomcraft.anvil.ElectricAnvilMenu menu) menu.setItemName(payload.name());
        });
        registrar.playToServer(ReplicatePayload.TYPE, ReplicatePayload.STREAM_CODEC, ModNetwork::handleReplicate);
        registrar.playToServer(MachineTogglePayload.TYPE, MachineTogglePayload.STREAM_CODEC, ModNetwork::handleToggle);
        registrar.playToServer(ChunkLoaderPayload.TYPE, ChunkLoaderPayload.STREAM_CODEC, (payload, context) -> {
            if (!(context.player() instanceof ServerPlayer player) || !inReach(player, payload.pos())) return;
            if (player.level().getBlockEntity(payload.pos()) instanceof com.atomcraft.block.entity.ChunkLoaderBlockEntity loader) {
                if (payload.cell() == com.atomcraft.block.entity.ChunkLoaderBlockEntity.CYCLE_SPAWN) loader.cycleSpawnMode();
                else loader.toggle(payload.cell());
            }
        });
        registrar.playToServer(SynthesizePayload.TYPE, SynthesizePayload.STREAM_CODEC, ModNetwork::handleSynthesize);
        registrar.playToServer(ReconstructSelectPayload.TYPE, ReconstructSelectPayload.STREAM_CODEC, (payload, context) -> {
            if (!(context.player() instanceof ServerPlayer player) || !inReach(player, payload.pos())) return;
            if (player.level().getBlockEntity(payload.pos()) instanceof com.atomcraft.organic.OrganicReconstructorBlockEntity machine) {
                var id = net.minecraft.resources.Identifier.tryParse(payload.mob());
                machine.select(id == null || payload.mob().isEmpty() ? null : com.atomcraft.organic.MobCompositions.type(id),
                        ResearchData.get(player.level().getServer()).scannedMobs(player.getUUID()));
            }
        });
        registrar.playToServer(ReconstructAreaPayload.TYPE, ReconstructAreaPayload.STREAM_CODEC, (payload, context) -> {
            if (!(context.player() instanceof ServerPlayer player) || !inReach(player, payload.pos())) return;
            if (player.level().getBlockEntity(payload.pos()) instanceof com.atomcraft.organic.OrganicReconstructorBlockEntity machine) {
                machine.adjustArea(payload.index(), Math.clamp(payload.delta(), -1, 1));
            }
        });
        registrar.playToServer(BrewSelectPayload.TYPE, BrewSelectPayload.STREAM_CODEC, (payload, context) -> {
            if (!(context.player() instanceof ServerPlayer player) || !inReach(player, payload.pos())) return;
            if (player.level().getBlockEntity(payload.pos()) instanceof com.atomcraft.brewing.BrewingMachineBlockEntity machine) {
                machine.select(com.atomcraft.brewing.BrewingMachineBlockEntity.target(payload.potion(), payload.form()),
                        ResearchData.get(player.level().getServer()).effects(player.getUUID()));
            }
        });
        registrar.playToServer(SideConfigPayload.TYPE, SideConfigPayload.STREAM_CODEC, (payload, context) -> {
            if (!(context.player() instanceof ServerPlayer player) || !inReach(player, payload.pos())) return;
            if (player.level().getBlockEntity(payload.pos()) instanceof com.atomcraft.block.entity.EnergyCellBlockEntity cell) {
                cell.setSide(com.atomcraft.energy.CellSide.byId(payload.side()), com.atomcraft.energy.SideMode.byId(payload.mode()));
            }
        });
        registrar.playToServer(PartitionPayload.TYPE, PartitionPayload.STREAM_CODEC, (payload, context) -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            ItemStack stack = player.getItemInHand(payload.offhand() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
            if (!(stack.getItem() instanceof ElementDiskItem)) return;
            if (payload.partition().isEmpty()) stack.remove(ModComponents.DISK_PARTITION.get());
            else stack.set(ModComponents.DISK_PARTITION.get(), payload.partition());
        });
        registrar.playToServer(JetpackPayload.TYPE, JetpackPayload.STREAM_CODEC, (payload, context) -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (payload.toggleHover()) com.atomcraft.equipment.EquipmentEvents.toggleHover(player);
            else com.atomcraft.equipment.EquipmentEvents.setJetState(player, Math.max(0, Math.min(2, payload.state())));
        });
        registrar.playToClient(MachineInfoPayload.TYPE, MachineInfoPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player().containerMenu instanceof BaseMenu menu && menu.containerId == payload.containerId()) {
                menu.setOwnerName(payload.ownerName());
            }
        });
    }

    private static boolean inReach(ServerPlayer player, BlockPos pos) {
        return player.level().isLoaded(pos)
                && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64;
    }

    private static void handleToggle(MachineTogglePayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || !inReach(player, payload.pos())) return;
        if (payload.action() == MachineTogglePayload.POD_LINK) {
            if (player.level().getBlockEntity(payload.pos()) instanceof com.atomcraft.restoration.RestorationPodBlockEntity pod) {
                pod.link(player);
                if (player.containerMenu instanceof BaseMenu menu) menu.resendInfo();
            }
            return;
        }
        if (payload.action() == MachineTogglePayload.PUMP_CLEAR) {
            if (player.level().getBlockEntity(payload.pos()) instanceof com.atomcraft.fluid.PumpBlockEntity pump) {
                pump.setClearSources(!pump.clearSources());
            }
            return;
        }
        if (player.level().getBlockEntity(payload.pos()) instanceof MachineBlockEntity machine && machine.hasPowerControl()) {
            if (payload.action() == MachineTogglePayload.REDSTONE) machine.setRedstoneMode(machine.redstoneMode().next());
            else machine.setEnabled(!machine.isSwitchedOn());
        }
    }

    private static void handleSynthesize(SynthesizePayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || !inReach(player, payload.pos())) return;
        if (player.level().getBlockEntity(payload.pos()) instanceof SynthesizerBlockEntity synthesizer) {
            synthesizer.select(payload.item());
        } else if (player.level().getBlockEntity(payload.pos()) instanceof com.atomcraft.block.entity.AlloyForgeBlockEntity forge) {
            forge.select(payload.item());
        }
    }

    private static void handleReplicate(ReplicatePayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        var level = player.level();
        if (!level.isLoaded(payload.pos())) return;
        if (player.distanceToSqr(payload.pos().getX() + 0.5, payload.pos().getY() + 0.5, payload.pos().getZ() + 0.5) > 64) return;
        if (level.getBlockEntity(payload.pos()) instanceof ReplicatorBlockEntity replicator) {
            if (payload.amount() <= 0) replicator.cancelJob();
            else replicator.startJob(player, payload.item(), payload.amount());
        }
    }

    /** Envia valores atômicos e pesquisa ao jogador (ao entrar e após /reload). */
    public static void syncAll(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new ValuesSyncPayload(AtomicValues.serverValues()));
        PacketDistributor.sendToPlayer(player, new AlloySyncPayload(com.atomcraft.alloy.AlloyRecipes.all()));
        syncResearch(player);
    }

    public static void syncResearch(ServerPlayer player) {
        var research = ResearchData.get(player.level().getServer());
        PacketDistributor.sendToPlayer(player, new ResearchSyncPayload(research.snapshot(player.getUUID()),
                List.copyOf(research.discovered(player.getUUID())), List.copyOf(research.effects(player.getUUID())),
                List.copyOf(research.scannedMobs(player.getUUID())),
                com.atomcraft.organic.MobCompositions.costs(player.level(), research.scannedMobs(player.getUUID()))));
    }

    private ModNetwork() {}
}
