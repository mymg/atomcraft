package com.atomcraft.organic;

import com.atomcraft.Config;
import com.atomcraft.block.MachineBlock;
import com.atomcraft.block.entity.MachineBlockEntity;
import com.atomcraft.block.entity.MachineStatus;
import com.atomcraft.storage.ElementNetwork;
import com.atomcraft.storage.EnergyReceiver;
import com.atomcraft.storage.FilteredItemHandler;
import com.atomcraft.upgrade.UpgradeType;
import com.atomcraft.upgrade.Upgrades;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Reconstrutor Orgânico: recria o mob escolhido (escaneado com o Scanner Biológico) a partir dos elementos da rede.
 * O mob nasce vivo na frente da máquina; com o chip de simulação, a morte dele é simulada e os drops vão para a saída.
 */
public class OrganicReconstructorBlockEntity extends MachineBlockEntity implements EnergyReceiver {

    public static final int OUTPUT_SLOTS = 9;
    public static final int DATA_PROGRESS = 0, DATA_STATUS = 1, DATA_ENERGY_LO = 2, DATA_ENERGY_HI = 3,
            DATA_CAPACITY_LO = 4, DATA_CAPACITY_HI = 5, DATA_MOB = 6, DATA_COUNT = 7;

    private final SimpleEnergyHandler energy = new SimpleEnergyHandler(
            Config.RECONSTRUCTOR_CAPACITY.get(), Config.REPLICATOR_MAX_INPUT.get(), 0) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            setChanged();
        }
    };
    private final FilteredItemHandler output = new FilteredItemHandler(OUTPUT_SLOTS, 64, (slot, resource) -> true, this::setChanged);
    /** Automação: só tira os drops da simulação. */
    private final ResourceHandler<ItemResource> automation = new DelegatingResourceHandler<>(output) {
        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return 0;
        }

        @Override
        public int insert(ItemResource resource, int amount, TransactionContext transaction) {
            return 0;
        }
    };

    private @Nullable EntityType<?> selected;
    private boolean reserved;
    private int progress, maxProgress;
    private long energyNeeded, energyUsed;
    private final List<ItemStack> pending = new ArrayList<>();

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            int stored = energy.getAmountAsInt(), capacity = energy.getCapacityAsInt();
            return switch (index) {
                case DATA_PROGRESS -> reserved ? permille(progress, maxProgress) : 0;
                case DATA_STATUS -> status.ordinal();
                case DATA_ENERGY_LO -> stored & 0xFFFF;
                case DATA_ENERGY_HI -> (stored >>> 16) & 0xFFFF;
                case DATA_CAPACITY_LO -> capacity & 0xFFFF;
                case DATA_CAPACITY_HI -> (capacity >>> 16) & 0xFFFF;
                case DATA_MOB -> selected == null ? 0 : BuiltInRegistries.ENTITY_TYPE.getId(selected) + 1;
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

    public OrganicReconstructorBlockEntity(BlockPos pos, BlockState state) {
        super(ModOrganic.RECONSTRUCTOR_ENTITY.get(), pos, state);
    }

    @Override
    public SimpleEnergyHandler energy() {
        return energy;
    }

    public FilteredItemHandler output() {
        return output;
    }

    public ResourceHandler<ItemResource> automation() {
        return automation;
    }

    public ContainerData data() {
        return data;
    }

    public @Nullable EntityType<?> selected() {
        return selected;
    }

    public boolean simulating() {
        return upgradeCount(UpgradeType.SIMULATION) > 0;
    }

    @Override
    public boolean supportsUpgrade(UpgradeType type) {
        return type == UpgradeType.SPEED || type == UpgradeType.EFFICIENCY || type == UpgradeType.SIMULATION;
    }

    /** Escolhe o mob (null limpa). Só aceita mobs que o jogador já escaneou. */
    public void select(@Nullable EntityType<?> type, Collection<Identifier> scanned) {
        if (type != null && (!MobCompositions.allowed(type) || !scanned.contains(BuiltInRegistries.ENTITY_TYPE.getKey(type)))) type = null;
        if (type == selected) return;
        refund();
        selected = type;
        setChanged();
    }

    private MobCompositions.@Nullable MobRecipe recipe() {
        return selected == null || !(level instanceof ServerLevel serverLevel) ? null : MobCompositions.get(serverLevel, selected);
    }

    private void refund() {
        MobCompositions.MobRecipe recipe = recipe();
        if (reserved && recipe != null) network().insert(recipe.cost(), 1);
        reserved = false;
        progress = maxProgress = 0;
        energyNeeded = energyUsed = 0;
    }

    /** Onde o mob nasce: o bloco na frente da máquina. */
    public BlockPos spawnPos() {
        Direction facing = getBlockState().hasProperty(MachineBlock.FACING) ? getBlockState().getValue(MachineBlock.FACING) : Direction.NORTH;
        return worldPosition.relative(facing);
    }

    @Override
    public void serverTick() {
        if (!(level instanceof ServerLevel serverLevel)) return;
        if (!flushPending()) {
            status = MachineStatus.OUTPUT_FULL;
            return;
        }
        if (selected == null) {
            status = MachineStatus.IDLE;
            return;
        }
        MobCompositions.MobRecipe recipe = recipe();
        if (recipe == null) {
            selected = null;
            status = MachineStatus.IDLE;
            setChanged();
            return;
        }
        boolean simulate = simulating();
        if (!reserved) {
            if (simulate ? !hasFreeOutput() : !canSpawn(serverLevel)) return;
            ElementNetwork network = network();
            if (!network.hasStorage()) {
                status = MachineStatus.NO_STORAGE;
                return;
            }
            if (!network.extract(recipe.cost(), 1)) {
                status = MachineStatus.NO_ELEMENTS;
                return;
            }
            reserved = true;
            progress = maxProgress = 0;
            energyUsed = 0;
        }

        int speed = upgradeCount(UpgradeType.SPEED);
        int newMax = Upgrades.ticks(recipe.ticks(), speed);
        progress = rescaleProgress(progress, maxProgress, newMax);
        maxProgress = newMax;
        energyNeeded = Upgrades.energy(recipe.energy(), speed, upgradeCount(UpgradeType.EFFICIENCY));

        if (progress < maxProgress || energyUsed < energyNeeded) {
            long perTick = (energyNeeded + maxProgress - 1) / Math.max(1, maxProgress);
            long want = Math.min(perTick, energyNeeded - energyUsed);
            if (want > 0) {
                if (energy.getAmountAsLong() < want) {
                    status = MachineStatus.NO_ENERGY;
                    return;
                }
                energy.set((int) (energy.getAmountAsLong() - want));
                energyUsed += want;
            }
            if (progress < maxProgress) progress++;
            status = MachineStatus.WORKING;
            setChanged();
            if (progress < maxProgress || energyUsed < energyNeeded) return;
        }

        if (simulate) {
            if (!simulate(serverLevel)) return;
        } else {
            if (!canSpawn(serverLevel)) return;
            BlockPos at = spawnPos();
            if (selected.spawn(serverLevel, at, EntitySpawnReason.SPAWNER) == null) {
                status = MachineStatus.NO_SPACE;
                return;
            }
            serverLevel.levelEvent(2004, at, 0); // partículas de spawner
        }
        reserved = false;
        progress = 0;
        setChanged();
    }

    /** Espaço livre na frente e não há mobs demais desse tipo por perto. */
    private boolean canSpawn(ServerLevel serverLevel) {
        if (selected == null) return false;
        BlockPos at = spawnPos();
        AABB box = selected.getSpawnAABB(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        if (!serverLevel.noCollision(box) || serverLevel.containsAnyLiquid(box)) {
            status = MachineStatus.NO_SPACE;
            return false;
        }
        EntityType<?> type = selected;
        int nearby = serverLevel.getEntitiesOfClass(Mob.class, new AABB(at).inflate(8), mob -> mob.getType() == type).size();
        if (nearby >= Config.RECONSTRUCTOR_MAX_NEARBY.get()) {
            status = MachineStatus.AREA_FULL;
            return false;
        }
        return true;
    }

    /** Simula a morte do mob e põe os drops na saída. */
    private boolean simulate(ServerLevel serverLevel) {
        if (selected == null || !hasFreeOutput()) {
            status = MachineStatus.OUTPUT_FULL;
            return false;
        }
        if (!(selected.create(serverLevel, EntitySpawnReason.SPAWNER) instanceof Mob mob)) return true;
        try {
            mob.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(spawnPos()));
            var killer = MobCompositions.killer(serverLevel);
            for (ItemStack stack : MobCompositions.drops(serverLevel, mob, killer)) if (!stack.isEmpty()) pending.add(stack.copy());
        } finally {
            mob.discard();
        }
        flushPending();
        return true;
    }

    private boolean hasFreeOutput() {
        for (int i = 0; i < OUTPUT_SLOTS; i++) if (output.getResource(i).isEmpty()) return true;
        status = MachineStatus.OUTPUT_FULL;
        return false;
    }

    private boolean flushPending() {
        if (pending.isEmpty()) return true;
        var iterator = pending.iterator();
        while (iterator.hasNext()) {
            ItemStack stack = iterator.next();
            try (Transaction transaction = Transaction.openRoot()) {
                int inserted = output.insert(ItemResource.of(stack), stack.getCount(), transaction);
                transaction.commit();
                stack.shrink(inserted);
            }
            if (stack.isEmpty()) iterator.remove();
        }
        setChanged();
        return pending.isEmpty();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.atomcraft.organic_reconstructor");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new OrganicReconstructorMenu(id, inventory, this);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level != null && !level.isClientSide()) {
            refund();
            dropContents(level, pos, output);
            for (ItemStack stack : pending) net.minecraft.world.Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
            pending.clear();
        }
    }

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energy.deserialize(input.childOrEmpty("energy"));
        output.deserialize(input.childOrEmpty("output"));
        selected = input.getString("mob").map(Identifier::tryParse).map(MobCompositions::type).orElse(null);
        reserved = input.getBooleanOr("reserved", false);
        progress = input.getIntOr("progress", 0);
        maxProgress = input.getIntOr("max_progress", 0);
        energyNeeded = input.getLongOr("energy_needed", 0L);
        energyUsed = input.getLongOr("energy_used", 0L);
        pending.clear();
        input.read("pending", ItemStack.CODEC.listOf()).ifPresent(list -> list.forEach(stack -> pending.add(stack.copy())));
    }

    @Override
    public void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energy.serialize(output.child("energy"));
        this.output.serialize(output.child("output"));
        if (selected != null) output.putString("mob", String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(selected)));
        output.putBoolean("reserved", reserved);
        output.putInt("progress", progress);
        output.putInt("max_progress", maxProgress);
        output.putLong("energy_needed", energyNeeded);
        output.putLong("energy_used", energyUsed);
        if (!pending.isEmpty()) output.store("pending", ItemStack.CODEC.listOf(), List.copyOf(pending));
    }
}
