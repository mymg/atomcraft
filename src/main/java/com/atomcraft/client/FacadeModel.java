package com.atomcraft.client;

import com.atomcraft.block.CableBlock;
import com.atomcraft.facade.FacadeHolder;
import com.atomcraft.fluid.PipeBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Modelo dos tubos e cabos com Façade: sem Façade desenha o modelo normal; com Façade desenha o modelo do bloco
 * escolhido no lugar (no próprio desenho dos chunks, então não some de longe).
 */
public class FacadeModel extends DelegateBlockStateModel {

    /** Chave de geometria: o mesmo estado com Façades diferentes não pode reaproveitar o desenho. */
    private record Key(BlockState state, @Nullable BlockState facade) {}

    public FacadeModel(BlockStateModel delegate) {
        super(delegate);
    }

    private static @Nullable BlockState facade(BlockAndTintGetter level, BlockPos pos) {
        return level.getModelData(pos).get(FacadeHolder.FACADE);
    }

    private static BlockStateModel modelOf(BlockState facade) {
        return Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(facade);
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
        BlockState facade = facade(level, pos);
        if (facade != null) {
            modelOf(facade).collectParts(level, pos, facade, random, parts);
        } else {
            super.collectParts(level, pos, state, random, parts);
        }
    }

    @Override
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        BlockState facade = facade(level, pos);
        return facade != null ? modelOf(facade).materialFlags(level, pos, facade) : super.materialFlags(level, pos, state);
    }

    @Override
    public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        BlockState facade = facade(level, pos);
        return facade != null ? modelOf(facade).particleMaterial(level, pos, facade) : super.particleMaterial(level, pos, state);
    }

    @Override
    public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        return new Key(state, facade(level, pos));
    }

    /** Troca o modelo de todos os estados de tubos e cabos pelo modelo com Façade. */
    public static void wrap(ModelEvent.ModifyBakingResult event) {
        event.getBakingResult().blockStateModels().replaceAll((state, model) ->
                state.getBlock() instanceof PipeBlock || state.getBlock() instanceof CableBlock ? new FacadeModel(model) : model);
    }
}
