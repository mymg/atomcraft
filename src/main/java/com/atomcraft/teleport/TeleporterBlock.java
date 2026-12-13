package com.atomcraft.teleport;

import com.atomcraft.block.TallMachineBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Teleporter: leva o jogador até outro Teleporter (escolhido na interface), gastando energia e hélio.
 * 2 blocos de altura (ver {@link TallMachineBlock}): cabos só conectam na metade de baixo.
 */
public class TeleporterBlock extends TallMachineBlock {

    public static final MapCodec<TeleporterBlock> CODEC = simpleCodec(TeleporterBlock::new);

    public TeleporterBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new TeleporterBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide() && !isUpper(state) && level.getBlockEntity(pos) instanceof TeleporterBlockEntity teleporter) {
            var custom = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_NAME);
            teleporter.setTeleporterName(custom != null ? custom.getString()
                    : "Teleporter " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ());
        }
    }
}
