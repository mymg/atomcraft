package com.atomcraft.organic;

import com.atomcraft.block.MachineBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Reconstrutor Orgânico: recria mobs escaneados a partir dos elementos da rede. */
public class OrganicReconstructorBlock extends MachineBlock {

    public static final MapCodec<OrganicReconstructorBlock> CODEC = simpleCodec(OrganicReconstructorBlock::new);

    public OrganicReconstructorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OrganicReconstructorBlockEntity(pos, state);
    }
}
