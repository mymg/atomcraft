package com.atomcraft.teleport;

import com.atomcraft.Config;
import com.atomcraft.block.entity.MachineBlockEntity;
import com.atomcraft.block.entity.MachineStatus;
import com.atomcraft.chemistry.ChemicalElement;
import com.atomcraft.chemistry.Composition;
import com.atomcraft.registry.ModBlockEntities;
import com.atomcraft.storage.EnergyReceiver;
import com.atomcraft.upgrade.UpgradeType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Teleporter: tem um nome e pode ser público ou privado. Na interface aparecem os outros Teleporters que o
 * jogador pode usar (os dele e os públicos, de qualquer dimensão); teleportar gasta energia deste Teleporter
 * e hélio da rede dele ({@link TeleportCost}). O jogador chega em cima do Teleporter de destino.
 */
public class TeleporterBlockEntity extends MachineBlockEntity implements EnergyReceiver, com.geckolib.animatable.GeoBlockEntity {

    private static final com.geckolib.animation.RawAnimation IDLE = com.geckolib.animation.RawAnimation.begin().thenLoop("idle");
    private final com.geckolib.animatable.instance.AnimatableInstanceCache cache =
            com.geckolib.util.GeckoLibUtil.createInstanceCache(this);

    @Override
    public void registerControllers(com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new com.geckolib.animation.AnimationController<TeleporterBlockEntity>("main", 0, test -> test.setAndContinue(IDLE)));
    }

    @Override
    public com.geckolib.animatable.instance.AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    /** Onde o jogador chega: na frente do Teleporter (o lado da tela), no chão. */
    public static BlockPos arrival(BlockState state, BlockPos pos) {
        Direction front = state.hasProperty(com.atomcraft.block.MachineBlock.FACING) ? state.getValue(com.atomcraft.block.MachineBlock.FACING) : Direction.NORTH;
        return pos.relative(front);
    }

    public static final int DATA_ENERGY_LO = 0, DATA_ENERGY_HI = 1, DATA_CAPACITY_LO = 2, DATA_CAPACITY_HI = 3, DATA_STATUS = 4,
            DATA_COUNT = 5;
    public static final int MAX_NAME = 32;
    private static final Composition ONE_HELIUM = new Composition(Map.of(ChemicalElement.HELIUM, 1L));
    /** Último teleporte de cada jogador (tempo do jogo), para a espera entre teleportes. */
    private static final Map<UUID, Long> LAST_USE = new HashMap<>();

    private final SimpleEnergyHandler energy = new SimpleEnergyHandler(Config.TELEPORTER_CAPACITY.get(),
            Math.max(1, Config.TELEPORTER_CAPACITY.get() / 20), 0) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            setChanged();
        }
    };

    private UUID id = UUID.randomUUID();
    private String name = "";
    private boolean isPublic;
    private boolean registered;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            int stored = energy.getAmountAsInt(), capacity = energy.getCapacityAsInt();
            return switch (index) {
                case DATA_ENERGY_LO -> stored & 0xFFFF;
                case DATA_ENERGY_HI -> (stored >>> 16) & 0xFFFF;
                case DATA_CAPACITY_LO -> capacity & 0xFFFF;
                case DATA_CAPACITY_HI -> (capacity >>> 16) & 0xFFFF;
                case DATA_STATUS -> status.ordinal();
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

    public TeleporterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TELEPORTER.get(), pos, state);
    }

    @Override
    public SimpleEnergyHandler energy() {
        return energy;
    }

    public ContainerData data() {
        return data;
    }

    public UUID id() {
        return id;
    }

    public String teleporterName() {
        return name;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public void setTeleporterName(String newName) {
        String clean = newName.strip();
        if (clean.length() > MAX_NAME) clean = clean.substring(0, MAX_NAME);
        if (clean.isEmpty()) return;
        name = clean;
        setChanged();
        register();
    }

    public void setPublic(boolean value) {
        isPublic = value;
        setChanged();
        register();
    }

    public TeleporterRegistry.Entry entry() {
        return new TeleporterRegistry.Entry(id, name, level == null ? Level.OVERWORLD.identifier() : level.dimension().identifier(),
                worldPosition, Optional.ofNullable(owner()), ownerName(), isPublic);
    }

    private void register() {
        if (level instanceof ServerLevel server) {
            TeleporterRegistry.get(server.getServer()).put(entry());
            registered = true;
        }
    }

    @Override
    public void serverTick() {
        if (!registered) register();
        status = energy.getAmountAsInt() > 0 ? MachineStatus.IDLE : MachineStatus.NO_ENERGY;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level instanceof ServerLevel server) TeleporterRegistry.get(server.getServer()).remove(id);
    }

    /** Custo para ir deste Teleporter até o destino. */
    public TeleportCost costTo(TeleporterRegistry.Entry target) {
        return TeleportCost.between(level == null ? Level.OVERWORLD.identifier() : level.dimension().identifier(), worldPosition,
                target.dimension(), target.pos());
    }

    /** Teleporta o jogador; devolve o motivo se não der (null = foi). */
    public @Nullable Component teleport(ServerPlayer player, UUID targetId) {
        if (!(level instanceof ServerLevel here)) return Component.translatable("message.atomcraft.teleport_failed");
        TeleporterRegistry registry = TeleporterRegistry.get(here.getServer());
        TeleporterRegistry.Entry target = registry.get(targetId);
        if (target == null || target.id().equals(id) || !target.visibleTo(player.getUUID())) {
            return Component.translatable("message.atomcraft.teleport_missing");
        }
        long now = here.getGameTime();
        Long last = LAST_USE.get(player.getUUID());
        if (last != null && now - last < Config.TELEPORTER_COOLDOWN.get() && now >= last) {
            return Component.translatable("message.atomcraft.teleport_cooldown");
        }
        ServerLevel destination = here.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, target.dimension()));
        if (destination == null) return Component.translatable("message.atomcraft.teleport_missing");
        destination.getChunk(target.pos());
        if (!(destination.getBlockEntity(target.pos()) instanceof TeleporterBlockEntity other) || !other.id().equals(target.id())) {
            registry.remove(target.id());
            return Component.translatable("message.atomcraft.teleport_missing");
        }
        BlockPos feet = arrival(destination.getBlockState(target.pos()), target.pos());
        if (!destination.getBlockState(feet).getCollisionShape(destination, feet).isEmpty()
                || !destination.getBlockState(feet.above()).getCollisionShape(destination, feet.above()).isEmpty()) {
            return Component.translatable("message.atomcraft.teleport_blocked");
        }
        TeleportCost cost = costTo(target);
        if (energy.getAmountAsLong() < cost.energy()) {
            return Component.translatable("message.atomcraft.teleport_no_energy", String.format("%,d", cost.energy()));
        }
        if (cost.helium() > 0 && !network().extract(ONE_HELIUM, cost.helium(), this)) {
            return Component.translatable("message.atomcraft.teleport_no_helium", cost.helium());
        }
        energy.set((int) (energy.getAmountAsLong() - cost.energy()));
        LAST_USE.put(player.getUUID(), now);
        here.playSound(null, worldPosition, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 0.8f, 1.2f);
        player.closeContainer();
        player.teleportTo(destination, feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5, Set.of(), player.getYRot(), player.getXRot(), true);
        destination.playSound(null, feet, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 0.8f, 1.2f);
        return null;
    }

    @Override
    public boolean supportsUpgrade(UpgradeType type) {
        return false;
    }

    @Override
    public Component getDisplayName() {
        return name.isEmpty() ? Component.translatable("block.atomcraft.teleporter") : Component.literal(name);
    }

    @Override
    public AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player player) {
        return new TeleporterMenu(windowId, inventory, this);
    }

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energy.deserialize(input.childOrEmpty("energy"));
        input.getString("teleporter_id").ifPresent(text -> {
            try {
                id = UUID.fromString(text);
            } catch (IllegalArgumentException ignored) {
                // mantém o id novo
            }
        });
        name = input.getStringOr("teleporter_name", "");
        isPublic = input.getBooleanOr("public", false);
        registered = false;
    }

    @Override
    public void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energy.serialize(output.child("energy"));
        output.putString("teleporter_id", id.toString());
        output.putString("teleporter_name", name);
        output.putBoolean("public", isPublic);
    }
}
