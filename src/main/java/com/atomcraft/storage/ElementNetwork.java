package com.atomcraft.storage;

import com.atomcraft.block.entity.DriveBlockEntity;
import com.atomcraft.chemistry.ChemicalElement;
import com.atomcraft.chemistry.Composition;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Uma rede de elementos: todos os blocos {@link NetworkNode} conectados a partir
 * de uma posição. O estoque da rede é a soma dos discos de todos os Drives.
 * <p>
 * Inserir e retirar são operações "tudo ou nada": ou a composição inteira cabe
 * (ou está disponível), ou nada é alterado.
 */
public final class ElementNetwork {

    public static final int MAX_NODES = 4096;
    public static final ElementNetwork EMPTY = new ElementNetwork(null, List.of(), List.of(), List.of(), List.of());
    /** Por quantos ticks o pedido de uma máquina com prioridade maior segura um elemento para ela. */
    public static final int CLAIM_TICKS = 40;

    /** Quem tira elementos da rede automaticamente (máquinas): respeita a reserva mínima e a prioridade. */
    public interface Requester {
        BlockPos requesterPos();

        int priority();
    }

    private record Claim(int priority, BlockPos owner, long expires) {}

    /** Pedidos de máquinas que ficaram sem algum elemento, por rede (dimensão + primeiro Drive). */
    private static final Map<String, Map<ChemicalElement, Claim>> CLAIMS = new java.util.HashMap<>();

    private final @org.jspecify.annotations.Nullable Level level;
    private final List<DriveBlockEntity> drives;
    private final List<EnergyReceiver> receivers;
    private final List<com.atomcraft.block.entity.TerminalBlockEntity> terminals;
    private final List<com.atomcraft.block.entity.MachineBlockEntity> machines;

    private ElementNetwork(@org.jspecify.annotations.Nullable Level level, List<DriveBlockEntity> drives, List<EnergyReceiver> receivers,
                           List<com.atomcraft.block.entity.TerminalBlockEntity> terminals, List<com.atomcraft.block.entity.MachineBlockEntity> machines) {
        this.level = level;
        this.drives = drives;
        this.receivers = receivers;
        this.terminals = terminals;
        this.machines = machines;
    }

    /** Máquinas conectadas à rede (para a lista do Terminal). */
    public List<com.atomcraft.block.entity.MachineBlockEntity> machines() {
        return machines;
    }

    public List<com.atomcraft.block.entity.TerminalBlockEntity> terminals() {
        return terminals;
    }

    /** Reserva mínima por elemento (a maior entre os Terminais da rede). */
    public Composition reserves() {
        EnumMap<ChemicalElement, Long> result = new EnumMap<>(ChemicalElement.class);
        for (var terminal : terminals) {
            if (terminal.isRemoved()) continue;
            terminal.reserves().elements().forEach((element, amount) -> result.merge(element, amount, Math::max));
        }
        return new Composition(result);
    }

    /** Quanto do elemento uma máquina pode usar: o estoque menos a reserva. */
    public long availableForMachines(ChemicalElement element) {
        return Math.max(0, totals().get(element) - reserves().get(element));
    }

    private @org.jspecify.annotations.Nullable String claimKey() {
        if (level == null) return null;
        BlockPos first = null;
        for (DriveBlockEntity drive : drives) {
            BlockPos pos = drive.getBlockPos();
            if (first == null || pos.compareTo(first) < 0) first = pos;
        }
        return first == null ? null : level.dimension().identifier() + "@" + first.asLong();
    }

    /** Algum elemento da composição está pedido por uma máquina de prioridade maior (que não é esta)? */
    private boolean claimedByHigher(Composition composition, Requester requester) {
        String key = claimKey();
        Map<ChemicalElement, Claim> claims = key == null ? null : CLAIMS.get(key);
        if (claims == null || level == null) return false;
        long now = level.getGameTime();
        claims.values().removeIf(claim -> claim.expires < now || claim.expires > now + CLAIM_TICKS);
        for (ChemicalElement element : composition.elements().keySet()) {
            Claim claim = claims.get(element);
            if (claim != null && claim.priority > requester.priority() && !claim.owner.equals(requester.requesterPos())) return true;
        }
        return false;
    }

    /** A máquina ficou sem estes elementos: segura-os para ela por um tempo (vale contra prioridades menores). */
    private void claim(Composition composition, long times, Requester requester) {
        String key = claimKey();
        if (key == null || level == null) return;
        Map<ChemicalElement, Claim> claims = CLAIMS.computeIfAbsent(key, k -> new EnumMap<>(ChemicalElement.class));
        Composition totals = totals(), reserves = reserves();
        long expires = level.getGameTime() + CLAIM_TICKS;
        for (var entry : composition.elements().entrySet()) {
            ChemicalElement element = entry.getKey();
            if (totals.get(element) - reserves.get(element) >= entry.getValue() * times) continue;
            Claim old = claims.get(element);
            if (old == null || old.expires < level.getGameTime() || old.priority <= requester.priority()) {
                claims.put(element, new Claim(requester.priority(), requester.requesterPos().immutable(), expires));
            }
        }
        if (CLAIMS.size() > 512) CLAIMS.clear();
    }

    private void release(Composition composition, Requester requester) {
        String key = claimKey();
        Map<ChemicalElement, Claim> claims = key == null ? null : CLAIMS.get(key);
        if (claims == null) return;
        for (ChemicalElement element : composition.elements().keySet()) {
            Claim claim = claims.get(element);
            if (claim != null && claim.owner.equals(requester.requesterPos())) claims.remove(element);
        }
    }

    /** Se a máquina pode tirar a composição agora (estoque acima da reserva e sem pedido de prioridade maior). */
    public boolean canExtract(Composition composition, long times, @org.jspecify.annotations.Nullable Requester requester) {
        if (requester == null) return canExtract(composition, times);
        if (claimedByHigher(composition, requester)) return false;
        Composition totals = totals(), reserves = reserves();
        for (var entry : composition.elements().entrySet()) {
            if (totals.get(entry.getKey()) - reserves.get(entry.getKey()) < entry.getValue() * times) return false;
        }
        return true;
    }

    /** Quantas unidades a máquina pode tirar (respeitando reserva e prioridade). */
    public long maxExtractable(Composition composition, @org.jspecify.annotations.Nullable Requester requester) {
        if (requester == null) return maxExtractable(composition);
        if (composition.isEmpty() || claimedByHigher(composition, requester)) return 0;
        Composition totals = totals(), reserves = reserves();
        long max = Long.MAX_VALUE;
        for (var entry : composition.elements().entrySet()) {
            max = Math.min(max, Math.max(0, totals.get(entry.getKey()) - reserves.get(entry.getKey())) / entry.getValue());
        }
        return max;
    }

    /** Retirada feita por uma máquina: respeita a reserva e a prioridade; se faltar, pede os elementos. */
    public boolean extract(Composition composition, long times, @org.jspecify.annotations.Nullable Requester requester) {
        if (requester == null) return extract(composition, times);
        if (claimedByHigher(composition, requester)) return false;
        if (!canExtract(composition, times, requester)) {
            claim(composition, times, requester);
            return false;
        }
        release(composition, requester);
        return extract(composition, times);
    }

    /** Esquece os pedidos (autoteste). */
    public static void clearClaims() {
        CLAIMS.clear();
    }

    /** Máquinas da rede que recebem energia dos geradores pelo Cabo Atômico. */
    public List<EnergyReceiver> receivers() {
        return receivers;
    }

    /** Busca em largura pelos blocos da rede conectados a {@code origin}. */
    public static ElementNetwork scan(Level level, BlockPos origin) {
        return scan(level, List.of(origin));
    }

    /** Busca a partir de várias origens (ex.: as portas de um multibloco), unindo tudo numa rede só. */
    public static ElementNetwork scan(Level level, java.util.Collection<BlockPos> origins) {
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        List<DriveBlockEntity> drives = new ArrayList<>();
        List<EnergyReceiver> receivers = new ArrayList<>();
        List<com.atomcraft.block.entity.TerminalBlockEntity> terminals = new ArrayList<>();
        List<com.atomcraft.block.entity.MachineBlockEntity> machines = new ArrayList<>();
        for (BlockPos origin : origins) {
            BlockPos start = origin.immutable();
            if (visited.add(start)) queue.add(start);
        }

        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            var blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof DriveBlockEntity drive) drives.add(drive);
            if (blockEntity instanceof EnergyReceiver receiver) receivers.add(receiver);
            if (blockEntity instanceof com.atomcraft.block.entity.TerminalBlockEntity terminal) terminals.add(terminal);
            if (blockEntity instanceof com.atomcraft.block.entity.MachineBlockEntity machine) machines.add(machine);
            if (blockEntity instanceof NetworkLink link) {
                // Portas de multiblocos ↔ controlador
                for (BlockPos linked : link.linkedNodes()) {
                    if (visited.size() < MAX_NODES && level.isLoaded(linked) && visited.add(linked.immutable())) queue.add(linked.immutable());
                }
            }
            BlockState here = level.getBlockState(pos);
            if (here.getBlock() instanceof NetworkNode node && node.isNetworkNode(here)) {
                for (BlockPos linked : node.linkedNodes(level, pos, here)) {
                    if (visited.size() < MAX_NODES && level.isLoaded(linked) && visited.add(linked.immutable())) queue.add(linked.immutable());
                }
            }
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (visited.contains(next) || visited.size() >= MAX_NODES || !level.isLoaded(next)) continue;
                if (NetworkNode.leaves(here, direction) && NetworkNode.connects(level.getBlockState(next), direction.getOpposite())) {
                    visited.add(next);
                    queue.add(next);
                }
            }
        }
        return new ElementNetwork(level, drives, receivers, terminals, machines);
    }

    public boolean hasStorage() {
        for (DriveBlockEntity drive : drives) {
            if (!drive.isRemoved() && drive.hasDisks()) return true;
        }
        return false;
    }

    /** Falso se algum Drive da rede foi removido desde a busca. */
    public boolean isStillValid() {
        for (DriveBlockEntity drive : drives) {
            if (drive.isRemoved()) return false;
        }
        for (EnergyReceiver receiver : receivers) {
            if (receiver.isRemoved()) return false;
        }
        for (var terminal : terminals) {
            if (terminal.isRemoved()) return false;
        }
        return true;
    }

    public long capacity() {
        long total = 0;
        for (DiskRef disk : disks()) total += disk.capacity;
        return total;
    }

    public long used() {
        long total = 0;
        for (DiskRef disk : disks()) total += disk.used();
        return total;
    }

    public Composition totals() {
        EnumMap<ChemicalElement, Long> totals = new EnumMap<>(ChemicalElement.class);
        for (DiskRef disk : disks()) disk.contents.forEach((element, amount) -> totals.merge(element, amount, Long::sum));
        return new Composition(totals);
    }

    public boolean canExtract(Composition composition, long times) {
        Composition totals = totals();
        for (var entry : composition.elements().entrySet()) {
            if (totals.get(entry.getKey()) < entry.getValue() * times) return false;
        }
        return true;
    }

    /** Quantas unidades da composição podem ser retiradas com o estoque atual. */
    public long maxExtractable(Composition composition) {
        if (composition.isEmpty()) return 0;
        Composition totals = totals();
        long max = Long.MAX_VALUE;
        for (var entry : composition.elements().entrySet()) {
            max = Math.min(max, totals.get(entry.getKey()) / entry.getValue());
        }
        return max;
    }

    public boolean canInsert(Composition composition, long times) {
        return distribute(disks(), composition, times);
    }

    public boolean insert(Composition composition, long times) {
        List<DiskRef> disks = disks();
        if (!distribute(disks, composition, times)) return false;
        commit(disks);
        return true;
    }

    /**
     * Distribui a composição pelos discos (nas cópias em memória), respeitando a capacidade e a
     * partição de cada disco. Ordem de preferência: discos particionados para o elemento, discos
     * que já têm o elemento, e por fim qualquer disco livre. O que não couber é destruído se algum disco
     * aceita o elemento e está marcado para voidar o excesso. Retorna falso se não couber tudo
     * (nesse caso as cópias ficam alteradas, mas nada é gravado).
     */
    private static boolean distribute(List<DiskRef> disks, Composition composition, long times) {
        for (var entry : composition.elements().entrySet()) {
            ChemicalElement element = entry.getKey();
            long remaining = entry.getValue() * times;
            for (int round = 0; round < 3 && remaining > 0; round++) {
                for (DiskRef disk : disks) {
                    if (remaining <= 0) break;
                    int preference = disk.partition.partitioned() && disk.partition.allows(element) ? 0
                            : disk.contents.containsKey(element) ? 1 : 2;
                    if (preference != round) continue;
                    long moved = Math.min(remaining, disk.room(element));
                    if (moved <= 0) continue;
                    disk.contents.merge(element, moved, Long::sum);
                    disk.dirty = true;
                    remaining -= moved;
                }
            }
            // Sem espaço: um disco marcado para voidar este elemento destrói o excesso
            if (remaining > 0 && disks.stream().anyMatch(disk -> disk.partition.voids(element))) remaining = 0;
            if (remaining > 0) return false;
        }
        return true;
    }

    public boolean extract(Composition composition, long times) {
        if (!canExtract(composition, times)) return false;
        List<DiskRef> disks = disks();
        for (var entry : composition.elements().entrySet()) {
            long remaining = entry.getValue() * times;
            for (DiskRef disk : disks) {
                if (remaining <= 0) break;
                long available = disk.contents.getOrDefault(entry.getKey(), 0L);
                long moved = Math.min(remaining, available);
                if (moved <= 0) continue;
                if (available - moved == 0) disk.contents.remove(entry.getKey());
                else disk.contents.put(entry.getKey(), available - moved);
                disk.dirty = true;
                remaining -= moved;
            }
        }
        commit(disks);
        return true;
    }

    private List<DiskRef> disks() {
        List<DiskRef> result = new ArrayList<>();
        for (DriveBlockEntity drive : drives) {
            if (drive.isRemoved()) continue;
            for (int slot = 0; slot < DriveBlockEntity.SLOTS; slot++) {
                ItemStack stack = drive.getDisk(slot);
                if (stack.getItem() instanceof ElementDiskItem disk) {
                    result.add(new DiskRef(drive, slot, disk.capacity(), ElementDiskItem.contents(stack),
                            ElementDiskItem.partition(stack)));
                }
            }
        }
        return result;
    }

    private static void commit(List<DiskRef> disks) {
        for (DiskRef disk : disks) {
            if (disk.dirty) disk.drive.setDiskContents(disk.slot, new Composition(disk.contents));
        }
    }

    private static final class DiskRef {
        final DriveBlockEntity drive;
        final int slot;
        final long capacity;
        final Map<ChemicalElement, Long> contents;
        final DiskPartition partition;
        boolean dirty;

        DiskRef(DriveBlockEntity drive, int slot, long capacity, Composition contents, DiskPartition partition) {
            this.drive = drive;
            this.slot = slot;
            this.capacity = capacity;
            this.partition = partition;
            this.contents = new EnumMap<>(ChemicalElement.class);
            this.contents.putAll(contents.elements());
        }

        long used() {
            long total = 0;
            for (long amount : contents.values()) total += amount;
            return total;
        }

        long free() {
            return Math.max(0, capacity - used());
        }

        /** Quanto ainda cabe do elemento neste disco (capacidade e partição). */
        long room(ChemicalElement element) {
            return Math.min(free(), partition.room(element, contents.getOrDefault(element, 0L)));
        }
    }
}
