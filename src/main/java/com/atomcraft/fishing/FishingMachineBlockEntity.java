package com.atomcraft.fishing;

import com.atomcraft.Config;
import com.atomcraft.block.entity.MachineBlockEntity;
import com.atomcraft.block.entity.MachineStatus;
import com.atomcraft.storage.EnergyReceiver;
import com.atomcraft.storage.FilteredItemHandler;
import com.atomcraft.upgrade.UpgradeType;
import com.atomcraft.upgrade.Upgrades;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Máquina de Pesca: simula a pesca de um jogador com a vara do slot.
 * <p>
 * A máquina fica em cima da água e a "boia" na superfície logo abaixo dela. A espera segue a do vanilla (Isca
 * encurta, chuva acelera, sem céu atrasa) e a fisgada usa a tabela de loot de pesca com a vara como ferramenta:
 * Sorte do Mar, águas abertas (5×5 e 2 de fundo em volta da boia, com ar em cima) para tesouros, bioma etc.
 * Modificadores globais de loot e o {@link ItemFishedEvent} de outros mods também valem. Cada fisgada gasta
 * durabilidade (Inquebrável conta) e a experiência conserta a vara com Remendo.
 */
public class FishingMachineBlockEntity extends MachineBlockEntity implements EnergyReceiver {

    public static final int SLOT_ROD = 0, SLOT_BAIT = 1, OUTPUT_START = 2, OUTPUT_SLOTS = 9, SLOTS = OUTPUT_START + OUTPUT_SLOTS;
    public static final int WATER_NONE = 0, WATER_SMALL = 1, WATER_OPEN = 2;
    public static final int DATA_PROGRESS = 0, DATA_STATUS = 1, DATA_ENERGY_LO = 2, DATA_ENERGY_HI = 3,
            DATA_CAPACITY_LO = 4, DATA_CAPACITY_HI = 5, DATA_WATER = 6, DATA_COUNT = 7;

    private static final GameProfile PROFILE = new GameProfile(UUID.fromString("5b0f3a2e-8c41-4d7a-9e52-a7c0f15e3b19"), "[AtomCraft]");

    private final SimpleEnergyHandler energy = new SimpleEnergyHandler(
            Config.FISHING_CAPACITY.get(), Math.max(1_000, Config.FISHING_ENERGY.get() * 20), 0) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            setChanged();
        }
    };
    private final FilteredItemHandler items = new FilteredItemHandler(SLOTS, 64, (slot, resource) -> switch (slot) {
        case SLOT_ROD -> isRod(resource.toStack(1));
        case SLOT_BAIT -> resource.toStack(1).is(ModFishing.BAIT);
        default -> true;
    }, this::setChanged).withCapacityLimit((slot, resource) -> slot == SLOT_ROD ? 1 : Integer.MAX_VALUE);
    /** Automação: entra vara e isca, sai o que foi pescado. */
    private final ResourceHandler<ItemResource> automation = new DelegatingResourceHandler<>(items) {
        @Override
        public boolean isValid(int index, ItemResource resource) {
            return index < OUTPUT_START ? super.isValid(index, resource) : resource.isEmpty();
        }

        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return index < OUTPUT_START ? super.insert(index, resource, amount, transaction) : 0;
        }

        @Override
        public int insert(ItemResource resource, int amount, TransactionContext transaction) {
            int inserted = 0;
            for (int i = 0; i < OUTPUT_START && inserted < amount; i++) inserted += insert(i, resource, amount - inserted, transaction);
            return inserted;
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

    /** O que não coube na saída fica aqui até liberar espaço (a máquina para de pescar). */
    private final List<ItemStack> pending = new ArrayList<>();
    private int progress, maxProgress;
    private int water = WATER_NONE;
    private @Nullable BlockPos bobber;
    private long waterCheckedAt = Long.MIN_VALUE;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            int stored = energy.getAmountAsInt(), capacity = energy.getCapacityAsInt();
            return switch (index) {
                case DATA_PROGRESS -> permille(progress, maxProgress);
                case DATA_STATUS -> status.ordinal();
                case DATA_ENERGY_LO -> stored & 0xFFFF;
                case DATA_ENERGY_HI -> (stored >>> 16) & 0xFFFF;
                case DATA_CAPACITY_LO -> capacity & 0xFFFF;
                case DATA_CAPACITY_HI -> (capacity >>> 16) & 0xFFFF;
                case DATA_WATER -> water;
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

    public FishingMachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModFishing.FISHING_MACHINE_ENTITY.get(), pos, state);
    }

    public static boolean isRod(ItemStack stack) {
        return !stack.isEmpty() && stack.canPerformAction(ItemAbilities.FISHING_ROD_CAST);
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

    public int waterState() {
        return water;
    }

    @Override
    public boolean supportsUpgrade(UpgradeType type) {
        return type == UpgradeType.SPEED || type == UpgradeType.EFFICIENCY;
    }

    @Override
    public void serverTick() {
        if (!(level instanceof ServerLevel serverLevel)) return;
        if (!flushPending()) {
            status = MachineStatus.OUTPUT_FULL;
            return;
        }
        if (serverLevel.getGameTime() - waterCheckedAt >= 40 || bobber == null) findWater(serverLevel);
        ItemStack rod = items.getStack(SLOT_ROD);
        if (!isRod(rod)) {
            status = MachineStatus.NO_ROD;
            progress = maxProgress = 0;
            return;
        }
        if (bobber == null) {
            status = MachineStatus.NO_WATER;
            progress = maxProgress = 0;
            return;
        }
        if (!hasFreeOutput()) {
            status = MachineStatus.OUTPUT_FULL;
            return;
        }
        long perTick = Upgrades.energy(Config.FISHING_ENERGY.get(), upgradeCount(UpgradeType.SPEED), upgradeCount(UpgradeType.EFFICIENCY));
        if (energy.getAmountAsLong() < perTick) {
            status = MachineStatus.NO_ENERGY;
            return;
        }
        energy.set((int) (energy.getAmountAsLong() - perTick));
        status = MachineStatus.WORKING;
        FakePlayer fisher = fisher(serverLevel);
        if (maxProgress <= 0) startWait(serverLevel, rod, fisher);
        // Mesmo ritmo do vanilla: a chuva às vezes adianta, ficar sem céu às vezes atrasa
        BlockPos above = bobber.above();
        int step = 1;
        if (serverLevel.getRandom().nextFloat() < 0.25f && serverLevel.isRainingAt(above)) step++;
        if (serverLevel.getRandom().nextFloat() < 0.5f && !serverLevel.canSeeSky(above)) step--;
        progress = Math.min(maxProgress, progress + step);
        setChanged();
        if (progress >= maxProgress) {
            reel(serverLevel, rod, fisher);
            progress = maxProgress = 0;
        }
    }

    private void startWait(ServerLevel serverLevel, ItemStack rod, FakePlayer fisher) {
        int lure = (int) (EnchantmentHelper.getFishingTimeReduction(serverLevel, rod, fisher) * 20);
        if (!items.getStack(SLOT_BAIT).isEmpty()) lure += Config.FISHING_BAIT_TICKS.get();
        // Espera até o peixe aparecer (100–600 ticks menos a Isca) + o tempo até ele morder (20–80)
        int wait = Math.max(1, serverLevel.getRandom().nextIntBetweenInclusive(100, 600) - lure) + serverLevel.getRandom().nextIntBetweenInclusive(20, 80);
        maxProgress = Upgrades.ticks(wait, upgradeCount(UpgradeType.SPEED), activeCryo());
        progress = 0;
    }

    private void reel(ServerLevel serverLevel, ItemStack rod, FakePlayer fisher) {
        if (bobber == null) return;
        boolean bait = !items.getStack(SLOT_BAIT).isEmpty();
        int luck = EnchantmentHelper.getFishingLuckBonus(serverLevel, rod, fisher) + (bait ? 1 : 0);
        int lure = (int) EnchantmentHelper.getFishingTimeReduction(serverLevel, rod, fisher);
        fisher.setPos(Vec3.atCenterOf(worldPosition));
        SimulatedHook hook = new SimulatedHook(fisher, serverLevel, luck, lure, water == WATER_OPEN);
        hook.setPos(Vec3.atBottomCenterOf(bobber));
        try {
            LootParams params = new LootParams.Builder(serverLevel)
                    .withParameter(LootContextParams.ORIGIN, hook.position())
                    .withParameter(LootContextParams.TOOL, rod)
                    .withParameter(LootContextParams.THIS_ENTITY, hook)
                    .withLuck(luck + fisher.getLuck())
                    .create(LootContextParamSets.FISHING);
            List<ItemStack> loot = serverLevel.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.FISHING).getRandomItems(params);
            ItemFishedEvent event = new ItemFishedEvent(loot, 1, hook);
            NeoForge.EVENT_BUS.post(event);
            int damage = event.getRodDamage();
            if (!event.isCanceled()) {
                for (ItemStack stack : event.getDrops()) if (!stack.isEmpty()) pending.add(stack.copy());
                if (bait) items.shrink(SLOT_BAIT, 1);
                // Experiência da fisgada (1–6): só conserta a vara (Remendo)
                int xp = serverLevel.getRandom().nextInt(6) + 1;
                int repair = EnchantmentHelper.modifyDurabilityToRepairFromXp(serverLevel, rod, xp);
                if (repair > 0 && rod.isDamaged()) rod.setDamageValue(Math.max(0, rod.getDamageValue() - repair));
            }
            if (damage > 0 && rod.isDamageableItem()) rod.hurtAndBreak(damage, serverLevel, fisher, item -> {});
            items.set(SLOT_ROD, rod.isEmpty() ? ItemResource.EMPTY : ItemResource.of(rod), rod.isEmpty() ? 0 : 1);
        } finally {
            fisher.fishing = null;
            hook.discard();
        }
        flushPending();
        setChanged();
    }

    private FakePlayer fisher(ServerLevel serverLevel) {
        FakePlayer fisher = FakePlayerFactory.get(serverLevel, PROFILE);
        fisher.setPos(Vec3.atCenterOf(worldPosition));
        return fisher;
    }

    /**
     * A boia fica na superfície da água logo abaixo da máquina (a máquina fica em cima da água, até 2 blocos de ar
     * entre ela e a água).
     */
    private void findWater(ServerLevel serverLevel) {
        waterCheckedAt = serverLevel.getGameTime();
        BlockPos found = null;
        for (int depth = 1; depth <= 3; depth++) {
            BlockPos pos = worldPosition.below(depth);
            if (isWaterSource(serverLevel, pos)) {
                found = pos;
                break;
            }
            if (!serverLevel.getBlockState(pos).isAir()) break;
        }
        int state = found == null ? WATER_NONE : isOpenWater(serverLevel, found, worldPosition) ? WATER_OPEN : WATER_SMALL;
        if (state != water) setChanged();
        bobber = found;
        water = state;
    }

    private static boolean isWaterSource(Level level, BlockPos pos) {
        FluidState fluid = level.getFluidState(pos);
        return fluid.is(FluidTags.WATER) && fluid.isSource();
    }

    /**
     * Águas abertas (como no vanilla, adaptado para a máquina em cima da água): em volta da boia, 5×5 de água-fonte na
     * superfície e na camada de baixo (2 de fundo), e a camada logo acima da água livre (ar ou vitória-régia). A
     * coluna da própria máquina não conta, então ela e o que estiver em cima dela (cabos, canos) não atrapalham.
     */
    public static boolean isOpenWater(Level level, BlockPos bobber, BlockPos machine) {
        for (BlockPos pos : BlockPos.betweenClosed(bobber.offset(-2, -1, -2), bobber.offset(2, 1, 2))) {
            int dy = pos.getY() - bobber.getY();
            if (dy <= 0) {
                if (!isOpenWaterBlock(level, pos)) return false;
            } else if (pos.getX() != machine.getX() || pos.getZ() != machine.getZ()) {
                BlockState state = level.getBlockState(pos);
                if (!state.isAir() && !state.is(Blocks.LILY_PAD)) return false;
            }
        }
        return true;
    }

    private static boolean isOpenWaterBlock(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        FluidState fluid = state.getFluidState();
        return fluid.is(FluidTags.WATER) && fluid.isSource() && state.getCollisionShape(level, pos).isEmpty();
    }

    private boolean hasFreeOutput() {
        for (int i = OUTPUT_START; i < SLOTS; i++) if (items.getResource(i).isEmpty()) return true;
        return false;
    }

    /** Põe o que ficou pendente na saída. Devolve false se ainda sobrou algo. */
    private boolean flushPending() {
        if (pending.isEmpty()) return true;
        var iterator = pending.iterator();
        while (iterator.hasNext()) {
            ItemStack stack = iterator.next();
            try (Transaction transaction = Transaction.openRoot()) {
                int inserted = 0;
                for (int i = OUTPUT_START; i < SLOTS && inserted < stack.getCount(); i++) {
                    inserted += items.insert(i, ItemResource.of(stack), stack.getCount() - inserted, transaction);
                }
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
        return Component.translatable("block.atomcraft.fishing_machine");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new FishingMachineMenu(id, inventory, this);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level != null && !level.isClientSide()) {
            dropContents(level, pos, items);
            for (ItemStack stack : pending) net.minecraft.world.Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
            pending.clear();
        }
    }

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energy.deserialize(input.childOrEmpty("energy"));
        items.deserialize(input.childOrEmpty("items"));
        pending.clear();
        input.read("pending", ItemStack.CODEC.listOf()).ifPresent(list -> list.forEach(stack -> pending.add(stack.copy())));
        progress = input.getIntOr("progress", 0);
        maxProgress = input.getIntOr("max_progress", 0);
        water = input.getIntOr("water", WATER_NONE);
    }

    @Override
    public void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energy.serialize(output.child("energy"));
        items.serialize(output.child("items"));
        if (!pending.isEmpty()) output.store("pending", ItemStack.CODEC.listOf(), List.copyOf(pending));
        output.putInt("progress", progress);
        output.putInt("max_progress", maxProgress);
        output.putInt("water", water);
    }

    /** Boia que não entra no mundo: só responde se a pesca é em águas abertas (usado pela tabela de loot). */
    private static final class SimulatedHook extends FishingHook {
        private final boolean openWater;

        SimulatedHook(Player player, Level level, int luck, int lure, boolean openWater) {
            super(player, level, luck, lure);
            this.openWater = openWater;
        }

        @Override
        public boolean isOpenWaterFishing() {
            return openWater;
        }
    }
}
