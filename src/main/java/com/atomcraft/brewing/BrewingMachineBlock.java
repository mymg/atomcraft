package com.atomcraft.brewing;

import com.atomcraft.block.MachineBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Máquina de Poções: monta poções a partir dos elementos da rede. */
public class BrewingMachineBlock extends MachineBlock {

    public static final MapCodec<BrewingMachineBlock> CODEC = simpleCodec(BrewingMachineBlock::new);

    public BrewingMachineBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BrewingMachineBlockEntity(pos, state);
    }
}
