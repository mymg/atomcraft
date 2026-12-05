package com.atomcraft.restoration;

import com.atomcraft.Config;
import com.atomcraft.block.MachineBlock;
import com.atomcraft.block.entity.MachineBlockEntity;
import com.atomcraft.block.entity.MachineStatus;
import com.atomcraft.block.entity.WirelessTransmitterBlockEntity;
import com.atomcraft.chemistry.ChemicalElement;
import com.atomcraft.chemistry.Composition;
import com.atomcraft.storage.EnergyReceiver;
import com.atomcraft.upgrade.UpgradeType;
import com.atomcraft.wireless.Wireless;
import com.geckolib.animatable.GeoBlockEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Cápsula de Restauração: funciona como uma cama (o jogador vinculado renasce na frente dela) e guarda um
 * "backup" do corpo, atualizado o tempo todo pelo Transmissor Sem Fio. Quando o jogador morre, a cápsula
 * reconstrói o corpo a partir dos elementos da rede (C, H, O, N, Ca, P) e de energia, e devolve o inventário
 * e a experiência que ele tinha logo antes de morrer.
 * <p>
 * Para o backup funcionar na hora da morte: o jogador é o vinculado (o dono), a cápsula está ligada e com energia
 * para uma restauração, já guardou os elementos do corpo (ela só os tira da rede quando todos estão lá na
 * quantidade certa, e aí ficam reservados) e um Transmissor Sem Fio dessa mesma rede alcança o jogador (cartão de
 * rede dele no transmissor). Sem isso, a morte é normal (itens caem).
 */
public class RestorationPodBlockEntity extends MachineBlockEntity implements EnergyReceiver, GeoBlockEntity {

    public static final int DATA_ENERGY_LO = 0, DATA_ENERGY_HI = 1, DATA_CAPACITY_LO = 2, DATA_CAPACITY_HI = 3,
            DATA_COST_LO = 4, DATA_COST_HI = 5, DATA_STATUS = 6, DATA_FLAGS = 7, DATA_COUNT = 8;
    public static final int FLAG_LINKED = 1, FLAG_ELEMENTS = 2, FLAG_TRANSMITTER = 4, FLAG_BACKUP = 8;

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.restoration_pod.idle");
    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    private final SimpleEnergyHandler energy = new SimpleEnergyHandler(capacity(), Math.max(1, capacity() / 100), 0) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            setChanged();
        }
    };

    /** Backup guardado (de quem morreu e ainda não renasceu). */
    private final List<ItemStack> backupItems = new ArrayList<>();
    private @Nullable UUID backupOwner;
    private int backupLevel, backupTotal;
    private float backupProgress;
    /** Elementos do corpo já tirados da rede e reservados para a próxima restauração. */
    private boolean elementsStored;
    private int flags;
    private int checkTimer;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            int stored = energy.getAmountAsInt(), capacity = energy.getCapacityAsInt(), cost = cost();
            return switch (index) {
                case DATA_ENERGY_LO -> stored & 0xFFFF;
                case DATA_ENERGY_HI -> (stored >>> 16) & 0xFFFF;
                case DATA_CAPACITY_LO -> capacity & 0xFFFF;
                case DATA_CAPACITY_HI -> (capacity >>> 16) & 0xFFFF;
                case DATA_COST_LO -> cost & 0xFFFF;
                case DATA_COST_HI -> (cost >>> 16) & 0xFFFF;
                case DATA_STATUS -> status.ordinal();
                case DATA_FLAGS -> flags;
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

    public RestorationPodBlockEntity(BlockPos pos, BlockState state) {
        super(ModRestoration.POD_ENTITY.get(), pos, state);
    }

    private static int capacity() {
        return Math.max(Config.POD_ENERGY.get(), Config.POD_CAPACITY.get());
    }

    public static int cost() {
        return Config.POD_ENERGY.get();
    }

    /** Elementos para reconstruir um corpo (configuração {@code restorationPod.bodyElements}). */
    public static Composition bodyCost() {
        Map<ChemicalElement, Long> elements = new EnumMap<>(ChemicalElement.class);
        Matcher matcher = Pattern.compile("([A-Z][a-z]?)\\s*(\\d+)").matcher(Config.POD_BODY.get());
        while (matcher.find()) {
            ChemicalElement element = ChemicalElement.bySymbol(matcher.group(1));
            if (element != null) elements.merge(element, Long.parseLong(matcher.group(2)), Long::sum);
        }
        return new Composition(elements);
    }

    @Override
    public SimpleEnergyHandler energy() {
        return energy;
    }

    public ContainerData data() {
        return data;
    }

    public boolean elementsStored() {
        return elementsStored;
    }

    public boolean hasBackup() {
        return backupOwner != null;
    }

    public @Nullable UUID backupOwner() {
        return backupOwner;
    }

    // ----- Vínculo -----

    /** Vincula o jogador: ele passa a renascer aqui e a ter o backup feito por esta cápsula. */
    public void link(Player player) {
        setOwner(player);
        if (level != null) player.setData(ModRestoration.POD_LINK, PodLink.of(level, worldPosition));
        setChanged();
    }

    /** Cápsula vinculada ao jogador (carrega a chunk se preciso), ou null. */
    public static @Nullable RestorationPodBlockEntity linkedPod(ServerPlayer player) {
        PodLink link = player.getData(ModRestoration.POD_LINK);
        if (link.isEmpty() || link.levelKey() == null) return null;
        ServerLevel level = player.level().getServer().getLevel(link.levelKey());
        if (level == null || !(level.getBlockEntity(link.pos()) instanceof RestorationPodBlockEntity pod)) return null;
        return player.getUUID().equals(pod.owner()) ? pod : null;
    }

    // ----- Backup -----

    public enum Result { OK, DISABLED, NO_ENERGY, NO_ELEMENTS, NO_SIGNAL, BUSY }

    /** O backup pode ser restaurado agora para este jogador? */
    public Result check(ServerPlayer player) {
        if (!isEnabled()) return Result.DISABLED;
        if (backupOwner != null && !backupOwner.equals(player.getUUID())) return Result.BUSY;
        if (energy.getAmountAsInt() < cost()) return Result.NO_ENERGY;
        if (!elementsStored) return Result.NO_ELEMENTS;
        if (Config.POD_NEEDS_TRANSMITTER.get()) {
            WirelessTransmitterBlockEntity transmitter = Wireless.find(player);
            if (transmitter == null || !network().receivers().contains(transmitter)) return Result.NO_SIGNAL;
        }
        return Result.OK;
    }

    /**
     * Guarda o inventário e a experiência do jogador (que está morrendo), gastando os elementos e a energia.
     * O inventário fica vazio, então nada cai no chão. Itens com Maldição do Desaparecimento ficam (e somem).
     */
    public void storeBackup(ServerPlayer player) {
        elementsStored = false;
        energy.set(Math.max(0, energy.getAmountAsInt() - cost()));
        Inventory inventory = player.getInventory();
        if (backupOwner == null) backupItems.clear();
        while (backupItems.size() < inventory.getContainerSize()) backupItems.add(ItemStack.EMPTY);
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty() || EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) continue;
            ItemStack previous = backupItems.get(slot);
            if (previous.isEmpty()) backupItems.set(slot, stack.copy());
            else backupItems.add(stack.copy());
            inventory.setItem(slot, ItemStack.EMPTY);
        }
        backupLevel = player.experienceLevel;
        backupProgress = player.experienceProgress;
        backupTotal = player.totalExperience;
        player.experienceLevel = 0;
        player.experienceProgress = 0;
        player.totalExperience = 0;
        backupOwner = player.getUUID();
        setChanged();
    }

    /** Devolve o backup ao jogador que acabou de renascer (cada item no mesmo espaço). */
    public void restore(ServerPlayer player) {
        if (!player.getUUID().equals(backupOwner)) return;
        Inventory inventory = player.getInventory();
        List<ItemStack> extra = new ArrayList<>();
        for (int slot = 0; slot < backupItems.size(); slot++) {
            ItemStack stack = backupItems.get(slot);
            if (stack.isEmpty()) continue;
            if (slot < inventory.getContainerSize() && inventory.getItem(slot).isEmpty()) inventory.setItem(slot, stack);
            else extra.add(stack);
        }
        for (ItemStack stack : extra) inventory.placeItemBackInInventory(stack);
        player.experienceLevel = backupLevel;
        player.experienceProgress = backupProgress;
        player.totalExperience = backupTotal;
        player.giveExperiencePoints(0);
        backupItems.clear();
        backupOwner = null;
        setChanged();
    }

    /** Onde o jogador renasce: dentro da cápsula, em cima da plataforma do meio. */
    public net.minecraft.world.phys.Vec3 respawnSpot() {
        return new net.minecraft.world.phys.Vec3(worldPosition.getX() + 0.5,
                worldPosition.getY() + RestorationPodBlock.platformHeight(getBlockState()), worldPosition.getZ() + 0.5);
    }

    public float respawnYaw() {
        return getBlockState().getValue(MachineBlock.FACING).toYRot();
    }

    // ----- Tick -----

    @Override
    public void serverTick() {
        if (level == null || checkTimer++ % 20 != 0) return;
        // Reserva os elementos do corpo só quando todos estão na rede na quantidade certa
        if (!elementsStored && network().canExtract(bodyCost(), 1) && network().extract(bodyCost(), 1)) {
            elementsStored = true;
            setChanged();
        }
        int f = 0;
        if (owner != null) f |= FLAG_LINKED;
        if (elementsStored) f |= FLAG_ELEMENTS;
        if (network().receivers().stream().anyMatch(r -> r instanceof WirelessTransmitterBlockEntity)) f |= FLAG_TRANSMITTER;
        if (backupOwner != null) f |= FLAG_BACKUP;
        flags = f;
        if (owner == null) status = MachineStatus.NO_OWNER;
        else if (energy.getAmountAsInt() < cost()) status = MachineStatus.NO_ENERGY;
        else if ((f & FLAG_ELEMENTS) == 0) status = MachineStatus.NO_ELEMENTS;
        else if (Config.POD_NEEDS_TRANSMITTER.get() && (f & FLAG_TRANSMITTER) == 0) status = MachineStatus.NO_TRANSMITTER;
        else status = MachineStatus.BACKUP_READY;
    }

    @Override
    protected void disabledTick() {
        checkTimer = 0;
    }

    @Override
    public boolean supportsUpgrade(UpgradeType type) {
        return false;
    }

    /** Quebrada com um backup guardado, os itens caem no chão. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level != null && !level.isClientSide()) {
            for (ItemStack stack : backupItems) {
                if (!stack.isEmpty()) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, stack);
            }
            backupItems.clear();
            // Devolve à rede os elementos reservados (se couberem)
            if (elementsStored) {
                network().insert(bodyCost(), 1);
                elementsStored = false;
            }
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.atomcraft.restoration_pod");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new RestorationPodMenu(id, inventory, this);
    }

    // ----- GeckoLib -----

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<RestorationPodBlockEntity>("main", 5, test -> test.setAndContinue(IDLE)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return geoCache;
    }

    // ----- Salvar -----

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energy.deserialize(input.childOrEmpty("energy"));
        backupItems.clear();
        input.read("backup_items", ItemStack.OPTIONAL_CODEC.listOf()).ifPresent(backupItems::addAll);
        backupOwner = input.read("backup_owner", net.minecraft.core.UUIDUtil.CODEC).orElse(null);
        backupLevel = input.getIntOr("backup_level", 0);
        backupTotal = input.getIntOr("backup_total", 0);
        backupProgress = input.getFloatOr("backup_progress", 0);
        elementsStored = input.getBooleanOr("elements_stored", false);
    }

    @Override
    public void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energy.serialize(output.child("energy"));
        output.putBoolean("elements_stored", elementsStored);
        if (backupOwner != null) {
            output.store("backup_items", ItemStack.OPTIONAL_CODEC.listOf(), backupItems);
            output.store("backup_owner", net.minecraft.core.UUIDUtil.CODEC, backupOwner);
            output.putInt("backup_level", backupLevel);
            output.putInt("backup_total", backupTotal);
            output.putFloat("backup_progress", backupProgress);
        }
    }
}
