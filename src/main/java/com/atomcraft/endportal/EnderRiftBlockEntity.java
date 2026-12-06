package com.atomcraft.endportal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.TheEndPortalBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Só existe para desenhar o céu estrelado do portal do Fim (o renderizador gira o desenho conforme o eixo). */
public class EnderRiftBlockEntity extends TheEndPortalBlockEntity {

    public EnderRiftBlockEntity(BlockPos pos, BlockState state) {
        super(ModEnderPortal.RIFT_ENTITY.get(), pos, state);
    }

    /** Desenha só as duas faces do plano (o renderizador vira o "em cima/embaixo" para o eixo da fenda). */
    @Override
    public boolean shouldRenderFace(Direction face) {
        return face.getAxis() == Direction.Axis.Y;
    }
}
