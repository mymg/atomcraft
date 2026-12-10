package com.atomcraft.fishing;

import com.atomcraft.block.MachineBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Máquina de Pesca: pesca sozinha na água encostada nela. */
public class FishingMachineBlock extends MachineBlock {

    public static final MapCodec<FishingMachineBlock> CODEC = simpleCodec(FishingMachineBlock::new);

    public FishingMachineBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FishingMachineBlockEntity(pos, state);
    }
}
