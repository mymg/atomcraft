package com.atomcraft.fluid;

import com.atomcraft.facade.FacadeHolder;
import com.atomcraft.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.model.data.ModelData;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

/** Tubo (fluido, energia ou itens): guarda a referência para a rede (refeita quando algo muda) e a Façade. */
public class PipeBlockEntity extends BlockEntity implements FacadeHolder {

    @Nullable PipeNetwork network;
    private @Nullable BlockState facade;

    public PipeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FLUID_PIPE.get(), pos, state);
    }

    public FluidTier tier() {
        return getBlockState().getBlock() instanceof PipeBlock pipe ? pipe.tier() : FluidTier.BASIC;
    }

    public PipeType type() {
        return getBlockState().getBlock() instanceof PipeBlock pipe ? pipe.type() : PipeType.FLUID;
    }

    public PipeNetwork network() {
        if (network == null || !network.isValid()) network = PipeNetwork.build(level, worldPosition, type(), tier());
        return network;
    }

    public void serverTick() {
        if (level != null) network().tick(level);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (network != null) network.invalidate();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        dropFacade();
    }

    // ----- Capacidades: o que outros blocos veem ao inserir neste tubo -----

    private boolean open(@Nullable Direction side) {
        return side == null || PipeBlock.side(getBlockState(), side) != PipeConnection.DISABLED;
    }

    public @Nullable ResourceHandler<FluidResource> handler(@Nullable Direction side) {
        return type() == PipeType.FLUID && open(side) ? new Inlet<>(side, Capabilities.Fluid.BLOCK, FluidResource.EMPTY) : null;
    }

    public @Nullable ResourceHandler<ItemResource> itemHandler(@Nullable Direction side) {
        return type() == PipeType.ITEM && open(side) ? new Inlet<>(side, Capabilities.Item.BLOCK, ItemResource.EMPTY) : null;
    }

    public @Nullable EnergyHandler energyHandler(@Nullable Direction side) {
        return type() == PipeType.ENERGY && open(side) ? new EnergyInlet(side) : null;
    }

    private final class Inlet<R extends Resource> implements ResourceHandler<R> {
        private final @Nullable Direction side;
        private final BlockCapability<ResourceHandler<R>, Direction> cap;
        private final R empty;

        Inlet(@Nullable Direction side, BlockCapability<ResourceHandler<R>, Direction> cap, R empty) {
            this.side = side;
            this.cap = cap;
            this.empty = empty;
        }

        @Override
        public int size() {
            return 1;
        }

        @Override
        public R getResource(int index) {
            return empty;
        }

        @Override
        public long getAmountAsLong(int index) {
            return 0;
        }

        @Override
        public long getCapacityAsLong(int index, R resource) {
            return type().rate(tier());
        }

        @Override
        public boolean isValid(int index, R resource) {
            return true;
        }

        @Override
        public int insert(int index, R resource, int amount, TransactionContext transaction) {
            if (level == null || resource.isEmpty() || amount <= 0) return 0;
            BlockPos source = side == null ? null : worldPosition.relative(side);
            return network().insertFromOutside(level, cap, resource, amount, source, transaction);
        }

        @Override
        public int extract(int index, R resource, int amount, TransactionContext transaction) {
            return 0;
        }
    }

    private final class EnergyInlet implements EnergyHandler {
        private final @Nullable Direction side;

        EnergyInlet(@Nullable Direction side) {
            this.side = side;
        }

        @Override
        public long getAmountAsLong() {
            return 0;
        }

        @Override
        public long getCapacityAsLong() {
            return type().rate(tier());
        }

        @Override
        public int insert(int amount, TransactionContext transaction) {
            if (level == null || amount <= 0) return 0;
            BlockPos source = side == null ? null : worldPosition.relative(side);
            return network().insertEnergy(level, amount, source, transaction);
        }

        @Override
        public int extract(int amount, TransactionContext transaction) {
            return 0;
        }
    }

    // ----- Façade -----

    @Override
    public @Nullable BlockState facade() {
        return facade;
    }

    @Override
    public void setFacadeState(@Nullable BlockState state) {
        facade = state;
    }

    @Override
    public ModelData getModelData() {
        return FacadeHolder.modelData(facade);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        BlockState previous = facade;
        facade = FacadeHolder.read(input);
        if (previous != facade) onFacadeLoaded();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        FacadeHolder.write(output, facade);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }
}
