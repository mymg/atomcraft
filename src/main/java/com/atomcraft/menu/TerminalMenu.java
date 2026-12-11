package com.atomcraft.menu;

import com.atomcraft.block.entity.MachineBlockEntity;
import com.atomcraft.block.entity.TerminalBlockEntity;
import com.atomcraft.chemistry.Composition;
import com.atomcraft.network.TerminalDataPayload;
import com.atomcraft.registry.ModBlocks;
import com.atomcraft.registry.ModMenus;
import com.atomcraft.storage.ElementNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Terminal de Elementos: sem slots; recebe o estoque, as reservas e a lista de máquinas da rede. */
public class TerminalMenu extends BaseMenu {

    public static final int WIDTH = 384, HEIGHT = 248;

    private int dataTimer = 20;
    private TerminalDataPayload lastSent;
    /** No cliente: o que o servidor mandou por último. */
    private Composition reserves = Composition.EMPTY;
    private List<TerminalDataPayload.Entry> machines = List.of();

    public static TerminalMenu client(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        return new TerminalMenu(id, inventory, buf.readBlockPos());
    }

    public TerminalMenu(int id, Inventory inventory, BlockPos pos) {
        super(ModMenus.TERMINAL.get(), id, inventory, pos);
    }

    @Override
    protected Block block() {
        return ModBlocks.TERMINAL.get();
    }

    public BlockPos pos() {
        return pos;
    }

    public Composition reserves() {
        return reserves;
    }

    public List<TerminalDataPayload.Entry> machines() {
        return machines;
    }

    public void receive(TerminalDataPayload payload) {
        reserves = payload.reserves();
        machines = payload.machines();
    }

    /** Máquinas da rede, em ordem de prioridade (maior primeiro) e nome. */
    public static List<TerminalDataPayload.Entry> entries(ElementNetwork network) {
        List<TerminalDataPayload.Entry> list = new ArrayList<>();
        for (MachineBlockEntity machine : network.machines()) {
            if (machine.isRemoved() || list.size() >= 512) continue;
            list.add(new TerminalDataPayload.Entry(machine.getBlockPos(), machine.getBlockState().getBlock(),
                    machine.status().ordinal(), machine.priority()));
        }
        list.sort(Comparator.comparingInt((TerminalDataPayload.Entry e) -> -e.priority())
                .thenComparing(e -> e.block().getDescriptionId())
                .thenComparing(TerminalDataPayload.Entry::pos));
        return list;
    }

    /** Força o próximo envio (depois de um ajuste). */
    public void resync() {
        dataTimer = 20;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (!(player instanceof ServerPlayer serverPlayer) || ++dataTimer < 20) return;
        dataTimer = 0;
        ElementNetwork network = ElementNetwork.scan(serverPlayer.level(), pos);
        Composition terminalReserves = serverPlayer.level().getBlockEntity(pos) instanceof TerminalBlockEntity terminal
                ? network.terminals().contains(terminal) ? network.reserves() : terminal.reserves() : Composition.EMPTY;
        TerminalDataPayload payload = new TerminalDataPayload(containerId, terminalReserves, entries(network));
        if (payload.equals(lastSent)) return;
        lastSent = payload;
        PacketDistributor.sendToPlayer(serverPlayer, payload);
    }
}
