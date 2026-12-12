package com.atomcraft.brewing;

import com.atomcraft.Config;
import com.atomcraft.block.entity.MachineBlockEntity;
import com.atomcraft.block.entity.MachineStatus;
import com.atomcraft.chemistry.Composition;
import com.atomcraft.storage.ElementNetwork;
import com.atomcraft.storage.EnergyReceiver;
import com.atomcraft.storage.FilteredItemHandler;
import com.atomcraft.upgrade.UpgradeType;
import com.atomcraft.upgrade.Upgrades;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

/**
 * Máquina de Poções: monta a poção escolhida direto dos elementos da rede, em levas de 3, gastando 3 garrafas de
 * vidro e energia. Só dá para escolher poções com efeitos já desbloqueados (analisando uma poção no Analisador).
 */
public class BrewingMachineBlockEntity extends MachineBlockEntity implements EnergyReceiver {

    public static final int SLOT_BOTTLES = 0, OUTPUT_START = 1, OUTPUT_SLOTS = 6, SLOTS = OUTPUT_START + OUTPUT_SLOTS;
    public static final int DATA_PROGRESS = 0, DATA_STATUS = 1, DATA_ENERGY_LO = 2, DATA_ENERGY_HI = 3,
            DATA_CAPACITY_LO = 4, DATA_CAPACITY_HI = 5, DATA_POTION = 6, DATA_FORM = 7, DATA_COUNT = 8;
    public static final Item[] FORMS = {Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION};

    private final SimpleEnergyHandler energy = new SimpleEnergyHandler(
            Config.REPLICATOR_CAPACITY.get(), Config.REPLICATOR_MAX_INPUT.get(), 0) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            setChanged();
        }
    };
    private final FilteredItemHandler items = new FilteredItemHandler(SLOTS, 64,
            (slot, resource) -> slot != SLOT_BOTTLES || resource.getItem() == Items.GLASS_BOTTLE, this::setChanged);
    /** Automação: entram garrafas, saem poções. */
    private final ResourceHandler<ItemResource> automation = new DelegatingResourceHandler<>(items) {
        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return index == SLOT_BOTTLES ? super.insert(index, resource, amount, transaction) : 0;
        }

        @Override
        public int insert(ItemResource resource, int amount, TransactionContext transaction) {
            return insert(SLOT_BOTTLES, resource, amount, transaction);
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return index >= OUTPUT_START ? super.extract(index, resource, amount, transaction) : 0;
        }

        @Override
        public int extract(ItemResource resource, int amount, TransactionContext transaction) {
            int extracted = 0;
            for (int i = OUTPUT_START; i < SLOTS && extracted < amount; i++) extracted += extract(i, resource, amount - extracted, transaction);
            return extracted;
        }
    };

    private PotionRecipes.@Nullable Target selected;
    private boolean reserved;
    private int progress, maxProgress;
    private long energyNeeded, energyUsed;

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
                case DATA_POTION -> selected == null ? 0 : BuiltInRegistries.POTION.getId(selected.potion().value()) + 1;
                case DATA_FORM -> selected == null ? 0 : selected.formIndex();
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

    public BrewingMachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBrewing.BREWING_MACHINE_ENTITY.get(), pos, state);
    }

    @Override
    public SimpleEnergyHandler energy() {
        return energy;
    }

    public FilteredItemHandler items() {
        return items;
    }

    public ResourceHandler<ItemResource> automation() {
        return automation;
    }

    public ContainerData data() {
        return data;
    }

    public PotionRecipes.@Nullable Target selected() {
        return selected;
    }

    /** Alvo a partir dos ids enviados pela interface (poção 0 limpa). */
    public static PotionRecipes.@Nullable Target target(int potionId, int form) {
        if (potionId <= 0 || form < 0 || form >= FORMS.length) return null;
        Holder<Potion> potion = BuiltInRegistries.POTION.get(potionId - 1).map(reference -> (Holder<Potion>) reference).orElse(null);
        return potion == null ? null : new PotionRecipes.Target(FORMS[form], potion);
    }

    private PotionRecipes.@Nullable Recipe recipe(PotionRecipes.@Nullable Target target) {
        if (target == null || level == null) return null;
        return PotionRecipes.get(level.potionBrewing(), level.isClientSide(), target);
    }

    /** Escolhe a poção (null limpa). Só aceita poções que o jogador já desbloqueou. */
    public void select(PotionRecipes.@Nullable Target target, java.util.Collection<Identifier> knownEffects) {
        if (target != null) {
            PotionRecipes.Recipe recipe = recipe(target);
            if (recipe == null || recipe.cost() == null || !target.unlockedBy(knownEffects)) target = null;
        }
        if (java.util.Objects.equals(target, selected)) return;
        refund();
        selected = target;
        setChanged();
    }

    private void refund() {
        PotionRecipes.Recipe recipe = recipe(selected);
        if (reserved && recipe != null && recipe.cost() != null) {
            network().insert(recipe.cost(), 1);
            try (Transaction transaction = Transaction.openRoot()) {
                items.insert(SLOT_BOTTLES, ItemResource.of(Items.GLASS_BOTTLE), PotionRecipes.BATCH, transaction);
                transaction.commit();
            }
        }
        reserved = false;
        progress = maxProgress = 0;
        energyNeeded = energyUsed = 0;
    }

    @Override
    public boolean supportsUpgrade(UpgradeType type) {
        return type == UpgradeType.SPEED || type == UpgradeType.EFFICIENCY;
    }

    @Override
    public void serverTick() {
        if (selected == null) {
            status = MachineStatus.IDLE;
            return;
        }
        PotionRecipes.Recipe recipe = recipe(selected);
        Composition cost = recipe == null ? null : recipe.cost();
        if (recipe == null || cost == null) {
            refund();
            selected = null;
            status = MachineStatus.IDLE;
            setChanged();
            return;
        }
        if (!reserved) {
            if (freeOutputs() < PotionRecipes.BATCH) {
                status = MachineStatus.OUTPUT_FULL;
                return;
            }
            if (items.getAmountAsInt(SLOT_BOTTLES) < PotionRecipes.BATCH) {
                status = MachineStatus.NO_BOTTLES;
                return;
            }
            ElementNetwork network = network();
            if (!network.hasStorage()) {
                status = MachineStatus.NO_STORAGE;
                return;
            }
            if (!network.extract(cost, 1, this)) {
                status = MachineStatus.NO_ELEMENTS;
                return;
            }
            items.shrink(SLOT_BOTTLES, PotionRecipes.BATCH);
            reserved = true;
            progress = maxProgress = 0;
            energyUsed = 0;
        }

        int speed = upgradeCount(UpgradeType.SPEED);
        int newMax = Upgrades.ticks(recipe.ticks(), speed, activeCryo());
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

        if (freeOutputs() < PotionRecipes.BATCH) {
            status = MachineStatus.OUTPUT_FULL;
            return;
        }
        ItemResource potion = ItemResource.of(selected.stack());
        int placed = 0;
        for (int i = OUTPUT_START; i < SLOTS && placed < PotionRecipes.BATCH; i++) {
            if (items.getResource(i).isEmpty()) {
                items.set(i, potion, 1);
                placed++;
            }
        }
        reserved = false;
        progress = 0;
        setChanged();
    }

    private int freeOutputs() {
        int free = 0;
        for (int i = OUTPUT_START; i < SLOTS; i++) if (items.getResource(i).isEmpty()) free++;
        return free;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.atomcraft.brewing_machine");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new BrewingMachineMenu(id, inventory, this);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level != null && !level.isClientSide()) {
            refund();
            dropContents(level, pos, items);
        }
    }

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energy.deserialize(input.childOrEmpty("energy"));
        items.deserialize(input.childOrEmpty("items"));
        Holder<Potion> potion = input.getString("potion").map(Identifier::tryParse)
                .flatMap(BuiltInRegistries.POTION::get).map(reference -> (Holder<Potion>) reference).orElse(null);
        int form = Math.clamp(input.getIntOr("form", 0), 0, FORMS.length - 1);
        selected = potion == null ? null : new PotionRecipes.Target(FORMS[form], potion);
        reserved = input.getBooleanOr("reserved", false);
        progress = input.getIntOr("progress", 0);
        maxProgress = input.getIntOr("max_progress", 0);
        energyNeeded = input.getLongOr("energy_needed", 0L);
        energyUsed = input.getLongOr("energy_used", 0L);
    }

    @Override
    public void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energy.serialize(output.child("energy"));
        items.serialize(output.child("items"));
        if (selected != null) {
            Identifier id = BuiltInRegistries.POTION.getKey(selected.potion().value());
            if (id != null) output.putString("potion", id.toString());
            output.putInt("form", selected.formIndex());
        }
        output.putBoolean("reserved", reserved);
        output.putInt("progress", progress);
        output.putInt("max_progress", maxProgress);
        output.putLong("energy_needed", energyNeeded);
        output.putLong("energy_used", energyUsed);
    }
}
