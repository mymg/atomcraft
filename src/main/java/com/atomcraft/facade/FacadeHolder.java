package com.atomcraft.facade;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.model.data.ModelData;
import net.neoforged.neoforge.model.data.ModelProperty;
import org.jspecify.annotations.Nullable;

/**
 * Bloco (tubo ou cabo) que pode ter uma Façade: fica com a aparência e a colisão de um bloco inteiro e continua
 * funcionando por dentro. A aparência chega ao modelo por {@link #FACADE} (ModelData) e é desenhada no lugar do
 * modelo do tubo pelo FacadeModel (cliente).
 */
public interface FacadeHolder {

    ModelProperty<BlockState> FACADE = new ModelProperty<>();

    @Nullable BlockState facade();

    /** Só troca o campo (sem avisar ninguém); use {@link #applyFacade}. */
    void setFacadeState(@Nullable BlockState state);

    private BlockEntity self() {
        return (BlockEntity) this;
    }

    /** Coloca ou tira a Façade, salva, manda para os clientes e redesenha. */
    default void applyFacade(@Nullable BlockState state) {
        setFacadeState(state);
        BlockEntity be = self();
        be.setChanged();
        Level level = be.getLevel();
        if (level != null) {
            BlockState block = be.getBlockState();
            level.sendBlockUpdated(be.getBlockPos(), block, block, Block.UPDATE_ALL);
            level.updateNeighborsAt(be.getBlockPos(), block.getBlock());
        }
    }

    /** No cliente, depois de receber a Façade: atualiza o ModelData e redesenha o bloco. */
    default void onFacadeLoaded() {
        BlockEntity be = self();
        Level level = be.getLevel();
        if (level != null && level.isClientSide()) {
            be.requestModelDataUpdate();
            BlockState block = be.getBlockState();
            level.sendBlockUpdated(be.getBlockPos(), block, block, Block.UPDATE_ALL);
        }
    }

    /** Solta a Façade como item (bloco quebrado). */
    default void dropFacade() {
        BlockEntity be = self();
        Level level = be.getLevel();
        BlockState state = facade();
        if (level == null || level.isClientSide() || state == null) return;
        BlockPos pos = be.getBlockPos();
        Block.popResource(level, pos, FacadeItem.of(state, 1));
        setFacadeState(null);
    }

    static ModelData modelData(@Nullable BlockState facade) {
        return facade == null ? ModelData.EMPTY : ModelData.of(FACADE, facade);
    }

    static @Nullable BlockState read(ValueInput input) {
        return input.read("facade", BlockState.CODEC).filter(state -> !state.isAir()).orElse(null);
    }

    static void write(ValueOutput output, @Nullable BlockState facade) {
        if (facade != null) output.store("facade", BlockState.CODEC, facade);
    }

    /** O bloco nesta posição tem Façade? (colisão de bloco inteiro) */
    static boolean covered(BlockGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof FacadeHolder holder && holder.facade() != null;
    }

    /** Agachado + mão vazia num bloco com Façade: devolve a Façade ao jogador. */
    static boolean tryRemove(Level level, BlockPos pos, Player player) {
        if (!player.isSecondaryUseActive() || !(level.getBlockEntity(pos) instanceof FacadeHolder holder) || holder.facade() == null) return false;
        if (!level.isClientSide()) {
            ItemStack item = FacadeItem.of(holder.facade(), 1);
            holder.applyFacade(null);
            if (!player.getInventory().add(item)) player.drop(item, false);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.8f, 1.0f);
        }
        return true;
    }

    /** Bloco que pode virar aparência de Façade: cubo inteiro, sem block entity, desenhado como modelo. */
    static boolean validLook(BlockState state, BlockGetter level, BlockPos pos) {
        return !state.isAir() && !state.hasBlockEntity() && state.isCollisionShapeFullBlock(level, pos)
                && state.getRenderShape() == net.minecraft.world.level.block.RenderShape.MODEL
                && !(state.getBlock() instanceof com.atomcraft.fluid.PipeBlock) && !state.is(Blocks.BEDROCK);
    }
}
