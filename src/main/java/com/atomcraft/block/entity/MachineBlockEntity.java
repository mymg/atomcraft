package com.atomcraft.block.entity;

import com.atomcraft.storage.ElementNetwork;
import com.atomcraft.storage.FilteredItemHandler;
import com.atomcraft.upgrade.UpgradeChipItem;
import com.atomcraft.upgrade.UpgradeType;
import com.atomcraft.upgrade.Upgrades;
import net.minecraft.core.BlockPos;
import java.util.List;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

/**
 * Base das máquinas: dono (quem colocou o bloco), acesso à rede de elementos
 * (com cache) e tick no servidor.
 */
public abstract class MachineBlockEntity extends BlockEntity implements MenuProvider, ElementNetwork.Requester {

    protected @Nullable UUID owner;
    protected String ownerName = "";
    protected MachineStatus status = MachineStatus.IDLE;
    /** Botão de ligar/desligar da interface. */
    private boolean enabled = true;
    /** Controle por redstone (aba da interface). */
    private RedstoneMode redstoneMode = RedstoneMode.IGNORED;
    /** Modo pulso: estado atual (cada pulso inverte) e o sinal do tick anterior. */
    private boolean pulseOn, lastSignal;
    private final FilteredItemHandler upgrades = createUpgrades();

    /** Prioridade na rede (Terminal de Elementos): maior pega os elementos em falta primeiro. */
    public static final int MIN_PRIORITY = -9, MAX_PRIORITY = 9;
    private int priority;

    private @Nullable ElementNetwork network;
    private long networkScanTime = Long.MIN_VALUE;

    protected MachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public abstract void serverTick();

    @Override
    public BlockPos requesterPos() {
        return worldPosition;
    }

    @Override
    public int priority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = Math.clamp(priority, MIN_PRIORITY, MAX_PRIORITY);
        setChanged();
    }

    /** Chamado pelo ticker do bloco: respeita o botão de ligar/desligar. */
    public final void tick() {
        updateRedstone();
        if (!enabled) {
            status = MachineStatus.DISABLED;
            disabledTick();
        } else if (!redstoneAllows()) {
            status = MachineStatus.WAITING_REDSTONE;
            disabledTick();
        } else {
            serverTick();
            tickCryo();
        }
        afterTick();
    }

    private void updateRedstone() {
        if (level == null || redstoneMode == RedstoneMode.IGNORED) return;
        boolean signal = level.hasNeighborSignal(worldPosition);
        if (redstoneMode == RedstoneMode.PULSE && signal && !lastSignal) {
            pulseOn = !pulseOn;
            setChanged();
        }
        lastSignal = signal;
    }

    /** Se o controle por redstone deixa a máquina trabalhar agora. */
    public boolean redstoneAllows() {
        return switch (redstoneMode) {
            case IGNORED -> true;
            case HIGH -> lastSignal;
            case LOW -> !lastSignal;
            case PULSE -> pulseOn;
        };
    }

    public RedstoneMode redstoneMode() {
        return redstoneMode;
    }

    public void setRedstoneMode(RedstoneMode mode) {
        this.redstoneMode = mode;
        if (level != null) lastSignal = level.hasNeighborSignal(worldPosition);
        setChanged();
    }

    /**
     * Chamado depois de cada tick (ligado ou desligado). Por padrão acende os geradores e
     * troca a animação das máquinas de 2 blocos enquanto trabalham.
     */
    protected void afterTick() {
        boolean working = status == MachineStatus.WORKING;
        setStateFlag(com.atomcraft.block.GeneratorBlock.LIT, working);
        setStateFlag(com.atomcraft.block.TallMachineBlock.ACTIVE, working);
    }

    /** Liga/desliga uma propriedade booleana do blockstate (se o bloco tiver), avisando o cliente. */
    protected void setStateFlag(net.minecraft.world.level.block.state.properties.BooleanProperty property, boolean value) {
        BlockState state = getBlockState();
        if (level != null && state.hasProperty(property) && state.getValue(property) != value) {
            level.setBlock(worldPosition, state.setValue(property, value), net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
        }
    }

    /** Tick com a máquina desligada (geradores continuam entregando a energia guardada). */
    protected void disabledTick() {}

    /** Se a máquina pode trabalhar agora: botão ligado e redstone permitindo. */
    public boolean isEnabled() {
        return enabled && redstoneAllows();
    }

    /** Posição do botão de ligar/desligar (sem considerar a redstone). */
    public boolean isSwitchedOn() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        setChanged();
    }

    /** Se a máquina tem botão de ligar/desligar. */
    public boolean hasPowerControl() {
        return true;
    }

    /** Slots da aba de upgrades: chips por padrão; o Reator de Fusão usa módulos. */
    protected FilteredItemHandler createUpgrades() {
        return new FilteredItemHandler(Upgrades.SLOTS, Upgrades.MAX_PER_SLOT,
                (slot, resource) -> resource.getItem() instanceof UpgradeChipItem chip && acceptsChip(chip.type()),
                this::setChanged);
    }

    /** Quais chips de upgrade a máquina aceita. */
    public boolean supportsUpgrade(UpgradeType type) {
        return false;
    }

    /** Criogenia: vale para as máquinas que aceitam velocidade (menos geradores e bomba, ver {@link #usesCryo()}). */
    public final boolean acceptsChip(UpgradeType type) {
        return type == UpgradeType.CRYO ? supportsUpgrade(UpgradeType.SPEED) && usesCryo() : supportsUpgrade(type);
    }

    /** Se o chip de criogenia acelera esta máquina. */
    protected boolean usesCryo() {
        return true;
    }

    private static final com.atomcraft.chemistry.Composition ONE_HELIUM =
            new com.atomcraft.chemistry.Composition(java.util.Map.of(com.atomcraft.chemistry.ChemicalElement.HELIUM, 1L));
    /** Até quando o hélio dos chips de criogenia já está pago (tempo do jogo). */
    private long cryoPaidUntil = Long.MIN_VALUE;
    private boolean cryoActive;

    /** Chips de criogenia em efeito agora (0 se faltou hélio). */
    public int activeCryo() {
        return cryoActive ? upgradeCount(UpgradeType.CRYO) : 0;
    }

    /** Paga o hélio dos chips de criogenia enquanto a máquina trabalha (um período por vez). */
    private void tickCryo() {
        int chips = upgradeCount(UpgradeType.CRYO);
        if (chips == 0 || level == null) {
            cryoActive = false;
            return;
        }
        if (status != MachineStatus.WORKING) return;
        long now = level.getGameTime();
        if (now < cryoPaidUntil && cryoActive) return;
        long helium = (long) chips * com.atomcraft.Config.CRYO_HELIUM.get();
        cryoActive = helium == 0 || network().extract(ONE_HELIUM, helium, this);
        cryoPaidUntil = now + com.atomcraft.Config.CRYO_PERIOD.get();
    }

    public FilteredItemHandler upgrades() {
        return upgrades;
    }

    /** Quantidade de chips instalados de um tipo (até {@link Upgrades#MAX_PER_TYPE}). */
    public int upgradeCount(UpgradeType type) {
        if (!acceptsChip(type)) return 0;
        int count = 0;
        for (int i = 0; i < upgrades.size(); i++) {
            if (upgrades.getResource(i).getItem() instanceof UpgradeChipItem chip && chip.type() == type) {
                count += upgrades.getAmountAsInt(i);
            }
        }
        return Math.min(Upgrades.MAX_PER_TYPE, count);
    }

    public MachineStatus status() {
        return status;
    }

    public void setOwner(Player player) {
        this.owner = player.getUUID();
        this.ownerName = player.getName().getString();
        setChanged();
    }

    public void setOwner(UUID uuid, String name) {
        this.owner = uuid;
        this.ownerName = name;
        setChanged();
    }

    public @Nullable UUID owner() {
        return owner;
    }

    public String ownerName() {
        return ownerName;
    }

    protected @Nullable ServerPlayer onlineOwner() {
        if (owner == null || level == null || level.getServer() == null) return null;
        return level.getServer().getPlayerList().getPlayer(owner);
    }

    /** De onde a busca da rede parte (multiblocos usam as portas). */
    protected java.util.Collection<BlockPos> networkOrigins() {
        return List.of(worldPosition);
    }

    /** Força uma nova busca da rede no próximo uso. */
    protected void invalidateNetwork() {
        network = null;
    }

    /** Rede conectada a esta máquina. Refeita a cada segundo ou quando um Drive some. */
    public ElementNetwork network() {
        Level lvl = getLevel();
        if (lvl == null) return ElementNetwork.EMPTY;
        long now = lvl.getGameTime();
        if (network == null || now - networkScanTime >= 20 || !network.isStillValid()) {
            network = ElementNetwork.scan(lvl, networkOrigins());
            networkScanTime = now;
        }
        return network;
    }

    protected boolean isClientSide() {
        return level != null && level.isClientSide();
    }

    /**
     * Mantém a fração já concluída quando a duração muda no meio da operação
     * (ex.: chips de velocidade instalados durante a produção).
     */
    protected static int rescaleProgress(int progress, int oldMax, int newMax) {
        if (oldMax <= 0 || oldMax == newMax) return progress;
        return (int) Math.min(newMax, (long) progress * newMax / oldMax);
    }

    protected static int permille(int progress, int max) {
        return max <= 0 ? 0 : (int) Math.min(1000, (long) progress * 1000 / max);
    }

    protected static void dropContents(Level level, BlockPos pos, FilteredItemHandler handler) {
        for (int i = 0; i < handler.size(); i++) {
            ItemStack stack = handler.getStack(i);
            if (!stack.isEmpty()) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level != null && !level.isClientSide()) dropContents(level, pos, upgrades);
    }

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        owner = input.read("owner", UUIDUtil.CODEC).orElse(null);
        ownerName = input.getStringOr("owner_name", "");
        enabled = input.getBooleanOr("enabled", true);
        redstoneMode = RedstoneMode.byId(input.getIntOr("redstone", 0));
        pulseOn = input.getBooleanOr("pulse_on", false);
        lastSignal = input.getBooleanOr("last_signal", false);
        priority = Math.clamp(input.getIntOr("priority", 0), MIN_PRIORITY, MAX_PRIORITY);
        upgrades.deserialize(input.childOrEmpty("upgrades"));
    }

    @Override
    public void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (owner != null) output.store("owner", UUIDUtil.CODEC, owner);
        output.putString("owner_name", ownerName);
        output.putBoolean("enabled", enabled);
        output.putInt("redstone", redstoneMode.ordinal());
        output.putBoolean("pulse_on", pulseOn);
        output.putBoolean("last_signal", lastSignal);
        if (priority != 0) output.putInt("priority", priority);
        upgrades.serialize(output.child("upgrades"));
    }

    /** Posição enviada ao cliente ao abrir o menu (vale também para o openMenu do vanilla, ex.: modo espectador). */
    @Override
    public void writeClientSideData(net.minecraft.world.inventory.AbstractContainerMenu menu, net.minecraft.network.RegistryFriendlyByteBuf buffer) {
        buffer.writeBlockPos(worldPosition);
    }
}
