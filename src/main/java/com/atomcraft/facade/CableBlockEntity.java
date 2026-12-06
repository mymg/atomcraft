package com.atomcraft.facade;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.model.data.ModelData;
import org.jspecify.annotations.Nullable;

/** Cabo Atômico: só guarda a Façade (o cabo em si não tem estado). */
public class CableBlockEntity extends BlockEntity implements FacadeHolder {

    private @Nullable BlockState facade;

    public CableBlockEntity(BlockPos pos, BlockState state) {
        super(ModFacadeEntities.CABLE.get(), pos, state);
    }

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
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        dropFacade();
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
