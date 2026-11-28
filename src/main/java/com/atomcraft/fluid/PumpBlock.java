package com.atomcraft.fluid;

import com.atomcraft.block.MachineBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Bomba: puxa fluidos do mundo para canos, tanques e o Atomizador. Cabos só conectam nas laterais (esquerda/direita). */
public class PumpBlock extends MachineBlock {

    public static final MapCodec<PumpBlock> CODEC = simpleCodec(PumpBlock::new);

    public PumpBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public boolean connectsOn(BlockState state, Direction side) {
        Direction facing = state.getValue(FACING);
        return side == facing.getClockWise() || side == facing.getCounterClockWise();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PumpBlockEntity(pos, state);
    }
}
