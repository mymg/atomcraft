package com.atomcraft.teleport;

import com.atomcraft.block.entity.MachineStatus;
import com.atomcraft.menu.BaseMenu;
import com.atomcraft.network.TeleporterListPayload;
import com.atomcraft.registry.ModBlocks;
import com.atomcraft.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Teleporter: energia e status por dados do menu; nome e destinos por {@link TeleporterListPayload}. */
public class TeleporterMenu extends BaseMenu {

    public static final int WIDTH = 240, HEIGHT = 222;

    private final ContainerData data;
    private int listTimer = 20;
    private TeleporterListPayload lastSent;
    /** No cliente: o que o servidor mandou por último. */
    private TeleporterListPayload list = new TeleporterListPayload(0, "", false, List.of());

    public static TeleporterMenu client(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        return new TeleporterMenu(id, inventory, buf.readBlockPos(), new SimpleContainerData(TeleporterBlockEntity.DATA_COUNT));
    }

    public TeleporterMenu(int id, Inventory inventory, TeleporterBlockEntity teleporter) {
        this(id, inventory, teleporter.getBlockPos(), teleporter.data());
    }

    private TeleporterMenu(int id, Inventory inventory, BlockPos pos, ContainerData data) {
        super(ModMenus.TELEPORTER.get(), id, inventory, pos);
        this.data = data;
        addMachineControlsWithoutUpgrades();
        addDataSlots(data);
    }

    @Override
    protected Block block() {
        return ModBlocks.TELEPORTER.get();
    }

    @Override
    protected boolean syncsNetwork() {
        return false;
    }

    public BlockPos pos() {
        return pos;
    }

    public int energy() {
        return combine(data.get(TeleporterBlockEntity.DATA_ENERGY_LO), data.get(TeleporterBlockEntity.DATA_ENERGY_HI));
    }

    public int capacity() {
        return combine(data.get(TeleporterBlockEntity.DATA_CAPACITY_LO), data.get(TeleporterBlockEntity.DATA_CAPACITY_HI));
    }

    public MachineStatus status() {
        return MachineStatus.byId(data.get(TeleporterBlockEntity.DATA_STATUS));
    }

    public TeleporterListPayload list() {
        return list;
    }

    public void receive(TeleporterListPayload payload) {
        list = payload;
    }

    /** Força o próximo envio (depois de um ajuste). */
    public void resync() {
        listTimer = 20;
    }

    /** Destinos que o jogador pode usar a partir deste Teleporter (os dele primeiro, depois por nome). */
    public static TeleporterListPayload build(int containerId, TeleporterBlockEntity here, ServerPlayer player) {
        List<TeleporterListPayload.Destination> out = new ArrayList<>();
        for (TeleporterRegistry.Entry entry : TeleporterRegistry.get(player.level().getServer()).list()) {
            if (entry.id().equals(here.id()) || !entry.visibleTo(player.getUUID())) continue;
            TeleportCost cost = here.costTo(entry);
            out.add(new TeleporterListPayload.Destination(entry.id(), entry.name(), entry.dimension(), entry.pos(), entry.ownerName(),
                    entry.isPublic(), cost.energy(), cost.helium()));
        }
        out.sort(Comparator.comparing((TeleporterListPayload.Destination d) -> !d.owner().equals(player.getName().getString()))
                .thenComparing(d -> d.name().toLowerCase(java.util.Locale.ROOT)));
        return new TeleporterListPayload(containerId, here.teleporterName(), here.isPublic(), out);
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (!(player instanceof ServerPlayer serverPlayer) || ++listTimer < 20) return;
        listTimer = 0;
        if (!(serverPlayer.level().getBlockEntity(pos) instanceof TeleporterBlockEntity here)) return;
        TeleporterListPayload payload = build(containerId, here, serverPlayer);
        if (payload.equals(lastSent)) return;
        lastSent = payload;
        PacketDistributor.sendToPlayer(serverPlayer, payload);
    }
}
