package com.atomcraft.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Rede de tubos ligados (mesmo tipo e nível). Não guarda nada: a cada período move até a vazão, direto dos
 * blocos em modo "puxar" (e do que for inserido de fora) para os blocos em modo normal, em rodízio.
 * Assim nada se perde quando a rede muda ou o mundo é salvo. Fluido e itens usam o mesmo código
 * ({@link ResourceHandler}); energia usa {@link EnergyHandler}.
 */
public final class PipeNetwork {

    /** Bloco ligado à rede: a posição dele, o lado por onde o tubo encosta e o modo. */
    record Endpoint(BlockPos pos, Direction face, boolean pull) {}

    private final PipeType type;
    private final FluidTier tier;
    private final Set<BlockPos> pipes;
    private final List<Endpoint> endpoints;
    private boolean valid = true;
    private long lastPeriod = Long.MIN_VALUE, lastTick = Long.MIN_VALUE;
    private int rotation;
    private final Budget budget = new Budget();

    private PipeNetwork(PipeType type, FluidTier tier, Set<BlockPos> pipes, List<Endpoint> endpoints) {
        this.type = type;
        this.tier = tier;
        this.pipes = pipes;
        this.endpoints = endpoints;
    }

    public boolean isValid() {
        return valid;
    }

    public void invalidate() {
        valid = false;
    }

    public int size() {
        return pipes.size();
    }

    public List<Endpoint> endpoints() {
        return endpoints;
    }

    public PipeType type() {
        return type;
    }

    /** Refaz as redes do tubo em {@code pos} e dos tubos vizinhos (colocado, quebrado ou lado trocado). */
    public static void invalidateAround(Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof PipeBlockEntity pipe && pipe.network != null) pipe.network.invalidate();
        for (Direction direction : Direction.values()) {
            if (level.getBlockEntity(pos.relative(direction)) instanceof PipeBlockEntity pipe && pipe.network != null) {
                pipe.network.invalidate();
            }
        }
    }

    static PipeNetwork build(@Nullable Level level, BlockPos start, PipeType type, FluidTier tier) {
        Set<BlockPos> pipes = new HashSet<>();
        List<Endpoint> endpoints = new ArrayList<>();
        if (level == null) return new PipeNetwork(type, tier, pipes, endpoints);
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start);
        pipes.add(start);
        List<PipeBlockEntity> members = new ArrayList<>();
        while (!queue.isEmpty() && pipes.size() < 4096) {
            BlockPos pos = queue.poll();
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof PipeBlock)) continue;
            if (level.getBlockEntity(pos) instanceof PipeBlockEntity pipe) members.add(pipe);
            for (Direction direction : Direction.values()) {
                PipeConnection connection = PipeBlock.side(state, direction);
                if (!connection.hasArm()) continue;
                BlockPos next = pos.relative(direction);
                BlockState neighbor = level.getBlockState(next);
                if (neighbor.getBlock() instanceof PipeBlock pipe) {
                    if (pipe.tier() == tier && pipe.type() == type
                            && PipeBlock.side(neighbor, direction.getOpposite()) == PipeConnection.NORMAL && pipes.add(next)) {
                        queue.add(next);
                    }
                } else {
                    endpoints.add(new Endpoint(next, direction.getOpposite(), connection == PipeConnection.PULL));
                }
            }
        }
        PipeNetwork network = new PipeNetwork(type, tier, pipes, endpoints);
        for (PipeBlockEntity member : members) {
            if (member.network != null && member.network != network) member.network.invalidate();
            member.network = network;
        }
        return network;
    }

    /** Começa um novo período (a vazão volta a ficar livre). */
    private void newPeriod(Level level) {
        long period = level.getGameTime() / type.period();
        if (period != lastPeriod) {
            lastPeriod = period;
            budget.used = 0;
        }
    }

    /** Uma vez por tick (o primeiro tubo da rede a rodar faz o trabalho). */
    void tick(Level level) {
        long now = level.getGameTime();
        if (now == lastTick) return;
        lastTick = now;
        if (now % type.period() != 0) return;
        transfer(level);
    }

    /** Faz uma transferência agora, fora do período (usado pelos testes). */
    public void transfer(Level level) {
        newPeriod(level);
        rotation++;
        switch (type) {
            case FLUID -> pullResources(level, Capabilities.Fluid.BLOCK);
            case ITEM -> pullResources(level, Capabilities.Item.BLOCK);
            case ENERGY -> pullEnergy(level);
        }
    }

    // ----- Fluido e itens -----

    private static <R extends Resource> @Nullable ResourceHandler<R> handler(Level level, BlockCapability<ResourceHandler<R>, Direction> cap,
                                                                           Endpoint endpoint) {
        if (!level.isLoaded(endpoint.pos())) return null;
        return level.getCapability(cap, endpoint.pos(), endpoint.face());
    }

    private <R extends Resource> void pullResources(Level level, BlockCapability<ResourceHandler<R>, Direction> cap) {
        for (Endpoint source : endpoints) {
            if (!source.pull()) continue;
            if (budget.left() <= 0) break;
            ResourceHandler<R> handler = handler(level, cap, source);
            if (handler == null) continue;
            for (int slot = 0; slot < handler.size() && budget.left() > 0; slot++) {
                R resource = handler.getResource(slot);
                if (resource.isEmpty() || handler.getAmountAsLong(slot) <= 0) continue;
                int movable;
                try (Transaction simulation = Transaction.openRoot()) {
                    int extracted = handler.extract(resource, budget.left(), simulation);
                    movable = extracted <= 0 ? 0 : route(level, cap, resource, extracted, source.pos(), simulation);
                }
                if (movable <= 0) continue;
                try (Transaction transaction = Transaction.openRoot()) {
                    int extracted = handler.extract(resource, movable, transaction);
                    int inserted = route(level, cap, resource, extracted, source.pos(), transaction);
                    if (inserted == extracted && inserted > 0) {
                        budget.used += inserted;
                        transaction.commit();
                    }
                }
            }
        }
    }

    /** Recurso inserido de fora (bomba, funil, outro mod): vai direto para os destinos, dentro da vazão. */
    <R extends Resource> int insertFromOutside(Level level, BlockCapability<ResourceHandler<R>, Direction> cap, R resource, int amount,
                                              @Nullable BlockPos source, TransactionContext transaction) {
        newPeriod(level);
        int allowed = Math.min(amount, budget.left());
        if (allowed <= 0) return 0;
        int inserted = route(level, cap, resource, allowed, source, transaction);
        if (inserted > 0) budget.consume(inserted, transaction);
        return inserted;
    }

    /** Entrega aos blocos em modo normal (menos a origem), começando por um diferente a cada período. */
    private <R extends Resource> int route(Level level, BlockCapability<ResourceHandler<R>, Direction> cap, R resource, int amount,
                                           @Nullable BlockPos except, TransactionContext transaction) {
        int inserted = 0;
        int count = endpoints.size();
        for (int i = 0; i < count && inserted < amount; i++) {
            Endpoint target = endpoints.get(Math.floorMod(rotation + i, count));
            if (target.pull() || target.pos().equals(except)) continue;
            ResourceHandler<R> handler = handler(level, cap, target);
            if (handler == null) continue;
            inserted += handler.insert(resource, amount - inserted, transaction);
        }
        return inserted;
    }

    // ----- Energia -----

    private static @Nullable EnergyHandler energy(Level level, Endpoint endpoint) {
        if (!level.isLoaded(endpoint.pos())) return null;
        return level.getCapability(Capabilities.Energy.BLOCK, endpoint.pos(), endpoint.face());
    }

    private void pullEnergy(Level level) {
        for (Endpoint source : endpoints) {
            if (!source.pull()) continue;
            if (budget.left() <= 0) break;
            EnergyHandler handler = energy(level, source);
            if (handler == null) continue;
            int movable;
            try (Transaction simulation = Transaction.openRoot()) {
                int extracted = handler.extract(budget.left(), simulation);
                movable = extracted <= 0 ? 0 : routeEnergy(level, extracted, source.pos(), simulation);
            }
            if (movable <= 0) continue;
            try (Transaction transaction = Transaction.openRoot()) {
                int extracted = handler.extract(movable, transaction);
                int inserted = routeEnergy(level, extracted, source.pos(), transaction);
                if (inserted == extracted && inserted > 0) {
                    budget.used += inserted;
                    transaction.commit();
                }
            }
        }
    }

    /** Energia inserida de fora (gerador, célula empurrando): direto para os destinos, dentro da vazão. */
    int insertEnergy(Level level, int amount, @Nullable BlockPos source, TransactionContext transaction) {
        newPeriod(level);
        int allowed = Math.min(amount, budget.left());
        if (allowed <= 0) return 0;
        int inserted = routeEnergy(level, allowed, source, transaction);
        if (inserted > 0) budget.consume(inserted, transaction);
        return inserted;
    }

    private int routeEnergy(Level level, int amount, @Nullable BlockPos except, TransactionContext transaction) {
        int inserted = 0;
        int count = endpoints.size();
        for (int i = 0; i < count && inserted < amount; i++) {
            Endpoint target = endpoints.get(Math.floorMod(rotation + i, count));
            if (target.pull() || target.pos().equals(except)) continue;
            EnergyHandler handler = energy(level, target);
            if (handler == null) continue;
            inserted += handler.insert(amount - inserted, transaction);
        }
        return inserted;
    }

    /** Quanto já passou pela rede neste período, desfeito se a transação de quem inseriu for cancelada. */
    private final class Budget extends SnapshotJournal<Integer> {
        int used;

        int left() {
            return type.rate(tier) - used;
        }

        void consume(int amount, TransactionContext transaction) {
            updateSnapshots(transaction);
            used += amount;
        }

        @Override
        protected Integer createSnapshot() {
            return used;
        }

        @Override
        protected void revertToSnapshot(Integer snapshot) {
            used = snapshot;
        }
    }
}
