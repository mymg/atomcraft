package com.atomcraft.anvil;

import com.atomcraft.block.MachineBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Bigorna Elétrica: funciona como a bigorna, gasta energia por operação e nunca quebra. */
public class ElectricAnvilBlock extends MachineBlock {

    public static final MapCodec<ElectricAnvilBlock> CODEC = simpleCodec(ElectricAnvilBlock::new);

    public ElectricAnvilBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ElectricAnvilBlockEntity(pos, state);
    }
}
