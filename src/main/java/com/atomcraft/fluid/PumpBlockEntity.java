package com.atomcraft.fluid;

import com.atomcraft.Config;
import com.atomcraft.block.entity.MachineBlockEntity;
import com.atomcraft.block.entity.MachineStatus;
import com.atomcraft.menu.PumpMenu;
import com.atomcraft.registry.ModBlockEntities;
import com.atomcraft.storage.EnergyReceiver;
import com.atomcraft.upgrade.UpgradeType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Bomba: puxa fontes de fluido de baixo dela (o lago ou poça inteira, até o alcance da configuração),
 * gastando energia por balde, e empurra o fluido para os blocos em volta (canos, tanques, Atomizador).
 * <ul>
 *   <li>Coleta primeiro as fontes mais baixas e, na mesma altura, as mais distantes (em X/Z), para não
 *       "ilhar" a si mesma ao secar o bloco logo abaixo.</li>
 *   <li>Por padrão a água não é removida (é infinita, como um poço), e lagos de outros fluidos com pelo
 *       menos {@code infinitePoolSize} fontes também contam como infinitos (como a lava do Create).</li>
 *   <li>No modo "remover fontes" (botão na tela) ela remove tudo, inclusive água, para limpar uma área;
 *       fontes de água que se regeneram nos blocos já secos são apagadas de novo.</li>
 * </ul>
 */
public class PumpBlockEntity extends MachineBlockEntity implements EnergyReceiver {

    public static final int CAPACITY = 16_000, BUCKET = 1000, PUSH_PER_TICK = 4_000;
    public static final int DATA_STATUS = 0, DATA_ENERGY_LO = 1, DATA_ENERGY_HI = 2, DATA_CAPACITY_LO = 3, DATA_CAPACITY_HI = 4,
            DATA_FLUID = 5, DATA_AMOUNT_LO = 6, DATA_AMOUNT_HI = 7, DATA_PROGRESS = 8, DATA_FLAGS = 9, DATA_COUNT = 10;
    public static final int FLAG_CLEAR = 1, FLAG_INFINITE = 2;
    private static final int MAX_SCAN = 8192, MAX_DRAINED = 4096, RESCAN_TICKS = 100;

    private final SimpleEnergyHandler energy = new SimpleEnergyHandler(Config.PUMP_CAPACITY.get(), 10_000, 0) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            setChanged();
        }
    };
    private final FluidTank tank = new FluidTank(CAPACITY, this::onTankChanged);
    private final ResourceHandler<FluidResource> automation = tank.extractOnly();
    private int progress;
    /** Modo "remover fontes": tira também a água e os lagos grandes (para limpar uma área). */
    private boolean clearSources;
    // Fila de fontes em ordem de coleta (refeita a cada RESCAN_TICKS ou quando acaba)
    private final ArrayDeque<BlockPos> targets = new ArrayDeque<>();
    private @Nullable Fluid targetFluid;
    private boolean infinite;
    private long lastScan = Long.MIN_VALUE;
    // Blocos já secos no modo "remover fontes" (a água que se regenera neles é apagada)
    private final Set<BlockPos> drained = new LinkedHashSet<>();
    private boolean dirtyClient;
    private int lastSentAmount = -1;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_STATUS -> status.ordinal();
                case DATA_ENERGY_LO -> energy.getAmountAsInt() & 0xFFFF;
                case DATA_ENERGY_HI -> (energy.getAmountAsInt() >>> 16) & 0xFFFF;
                case DATA_CAPACITY_LO -> energy.getCapacityAsInt() & 0xFFFF;
                case DATA_CAPACITY_HI -> (energy.getCapacityAsInt() >>> 16) & 0xFFFF;
                case DATA_FLUID -> tank.fluidId();
                case DATA_AMOUNT_LO -> tank.amount() & 0xFFFF;
                case DATA_AMOUNT_HI -> (tank.amount() >>> 16) & 0xFFFF;
                case DATA_PROGRESS -> permille(progress, ticksPerBucket());
                case DATA_FLAGS -> (clearSources ? FLAG_CLEAR : 0) | (infinite && !targets.isEmpty() ? FLAG_INFINITE : 0);
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public PumpBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PUMP.get(), pos, state);
    }

    @Override
    public SimpleEnergyHandler energy() {
        return energy;
    }

    public FluidTank tank() {
        return tank;
    }

    public ResourceHandler<FluidResource> automation() {
        return automation;
    }

    public ContainerData data() {
        return data;
    }

    public boolean clearSources() {
        return clearSources;
    }

    public void setClearSources(boolean clear) {
        clearSources = clear;
        targets.clear();
        drained.clear();
        lastScan = Long.MIN_VALUE;
        setChanged();
    }

    /** A fonte atual conta como infinita (não é removida)? */
    public boolean isInfinite() {
        return infinite && !targets.isEmpty();
    }

    private void onTankChanged() {
        setChanged();
        dirtyClient = true;
    }

    private int ticksPerBucket() {
        return Math.max(1, Config.PUMP_TICKS.get() >> Math.min(3, upgradeCount(UpgradeType.SPEED)));
    }

    @Override
    protected boolean usesCryo() {
        return false;
    }

    @Override
    public boolean supportsUpgrade(UpgradeType type) {
        return type == UpgradeType.SPEED;
    }

    @Override
    public void serverTick() {
        if (level == null) return;
        push();
        sweepDrained();
        syncClient();
        if (tank.amount() + BUCKET > tank.capacity()) {
            status = MachineStatus.OUTPUT_FULL;
            return;
        }
        BlockPos source = findSource();
        if (source == null) {
            status = MachineStatus.IDLE;
            progress = 0;
            drained.clear();
            return;
        }
        int cost = Config.PUMP_ENERGY.get();
        if (energy.getAmountAsInt() < cost) {
            status = MachineStatus.NO_ENERGY;
            return;
        }
        status = MachineStatus.WORKING;
        if (++progress < ticksPerBucket()) return;
        progress = 0;
        if (pump(source)) energy.set(energy.getAmountAsInt() - cost);
        setChanged();
    }

    /** Próxima fonte a coletar: a mais baixa e, na mesma altura, a mais distante da bomba em X/Z. */
    public @Nullable BlockPos findSource() {
        if (level == null) return null;
        if (level.getGameTime() - lastScan >= RESCAN_TICKS || targets.isEmpty()) scan();
        BlockPos next = firstValid();
        if (next == null && lastScan != level.getGameTime()) {
            scan();
            next = firstValid();
        }
        return next;
    }

    private @Nullable BlockPos firstValid() {
        while (!targets.isEmpty()) {
            BlockPos pos = targets.peek();
            if (isSource(pos)) return pos;
            targets.poll();
        }
        return null;
    }

    private boolean isSource(BlockPos pos) {
        if (level == null || targetFluid == null || !level.isLoaded(pos)) return false;
        FluidState state = level.getFluidState(pos);
        return state.isSource() && state.getType().isSame(targetFluid) && level.getBlockState(pos).getBlock() instanceof BucketPickup;
    }

    /** Percorre o lago ligado ao bloco de baixo, conta as fontes e monta a fila de coleta. */
    private void scan() {
        if (level == null) return;
        lastScan = level.getGameTime();
        targets.clear();
        infinite = false;
        targetFluid = null;
        BlockPos start = worldPosition.below();
        FluidState first = level.getFluidState(start);
        if (first.isEmpty()) return;
        Fluid fluid = first.getType() instanceof FlowingFluid flowing ? flowing.getSource() : first.getType();
        if (!tank.isEmpty() && !tank.fluid().isSame(fluid)) return;
        int range = Config.PUMP_RANGE.get();
        List<BlockPos> sources = new ArrayList<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>();
        queue.add(start);
        seen.add(start);
        while (!queue.isEmpty() && seen.size() < MAX_SCAN) {
            BlockPos pos = queue.poll();
            FluidState state = level.getFluidState(pos);
            if (state.isEmpty() || !state.getType().isSame(fluid)) continue;
            if (state.isSource() && level.getBlockState(pos).getBlock() instanceof BucketPickup) sources.add(pos);
            for (Direction direction : Direction.values()) {
                if (direction == Direction.UP && pos.getY() >= start.getY()) continue;
                BlockPos next = pos.relative(direction);
                if (next.distManhattan(start) > range || !level.isLoaded(next) || !seen.add(next)) continue;
                queue.add(next);
            }
        }
        if (sources.isEmpty()) return;
        targetFluid = fluid;
        int pool = Config.PUMP_INFINITE_POOL.get();
        infinite = !clearSources && (fluid.isSame(Fluids.WATER) ? Config.PUMP_INFINITE_WATER.get() : pool > 0 && sources.size() >= pool);
        if (infinite) {
            // Não remove nada: tira sempre da fonte mais próxima (a primeira da busca)
            targets.add(sources.getFirst());
            return;
        }
        int cx = worldPosition.getX(), cz = worldPosition.getZ();
        sources.sort(Comparator.<BlockPos>comparingInt(BlockPos::getY)
                .thenComparing(Comparator.<BlockPos>comparingLong(p -> {
                    long dx = p.getX() - cx, dz = p.getZ() - cz;
                    return dx * dx + dz * dz;
                }).reversed()));
        targets.addAll(sources);
    }

    private boolean pump(BlockPos pos) {
        if (level == null || targetFluid == null) return false;
        Fluid stored;
        if (infinite) {
            stored = targetFluid;
        } else {
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof BucketPickup pickup)) return false;
            ItemStack bucket = pickup.pickupBlock(null, level, pos, state);
            targets.remove(pos);
            if (bucket.isEmpty()) return false;
            stored = bucket.getItem() instanceof BucketItem bucketItem ? bucketItem.getContent() : targetFluid;
            if (clearSources && drained.size() < MAX_DRAINED) drained.add(pos.immutable());
        }
        if (stored == Fluids.EMPTY) return false;
        FluidStack current = tank.stack();
        tank.setStack(new FluidStack(stored, current.isEmpty() ? BUCKET : current.getAmount() + BUCKET));
        return true;
    }

    /** Modo "remover fontes": apaga fontes que se regeneraram em blocos já secos (água infinita). */
    private void sweepDrained() {
        if (level == null || !clearSources || drained.isEmpty() || targetFluid == null || level.getGameTime() % 2 != 0) return;
        for (BlockPos pos : drained) {
            if (!level.isLoaded(pos)) continue;
            FluidState state = level.getFluidState(pos);
            if (!state.isSource() || !state.getType().isSame(targetFluid)) continue;
            BlockState block = level.getBlockState(pos);
            if (block.getBlock() instanceof LiquidBlock) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            } else if (block.getBlock() instanceof BucketPickup pickup) {
                pickup.pickupBlock(null, level, pos, block);
            }
        }
    }

    /** Manda o nível do fluido para o cliente (desenhado dentro da bomba) sem um pacote por tick. */
    private void syncClient() {
        if (level == null || !dirtyClient) return;
        if (level.getGameTime() % 5 == 0 || tank.isEmpty() || lastSentAmount <= 0) {
            dirtyClient = false;
            if (tank.amount() != lastSentAmount) {
                lastSentAmount = tank.amount();
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    /** Empurra o fluido para canos, tanques e máquinas em volta (menos para baixo). */
    private void push() {
        if (level == null || tank.isEmpty()) return;
        int budget = PUSH_PER_TICK;
        for (Direction direction : Direction.values()) {
            if (direction == Direction.DOWN || budget <= 0 || tank.isEmpty()) continue;
            ResourceHandler<FluidResource> target = level.getCapability(Capabilities.Fluid.BLOCK, worldPosition.relative(direction), direction.getOpposite());
            if (target == null) continue;
            try (Transaction transaction = Transaction.openRoot()) {
                int moved = ResourceHandlerUtil.move(tank, target, resource -> true, budget, transaction);
                if (moved > 0) {
                    budget -= moved;
                    transaction.commit();
                }
            }
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.atomcraft.pump");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new PumpMenu(id, inventory, this);
    }

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energy.deserialize(input.childOrEmpty("energy"));
        tank.deserialize(input.childOrEmpty("tank"));
        progress = input.getIntOr("progress", 0);
        clearSources = input.getBooleanOr("clear_sources", false);
    }

    @Override
    public void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energy.serialize(output.child("energy"));
        tank.serialize(output.child("tank"));
        output.putInt("progress", progress);
        output.putBoolean("clear_sources", clearSources);
    }
}
