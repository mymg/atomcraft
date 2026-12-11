package com.atomcraft.compat.ae2;

import com.atomcraft.storage.NetworkNode;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/** Interface ME Atômica: encosta num cabo do AE2 de um lado e num Cabo Atômico do outro. */
public class MeAtomicInterfaceBlock extends BaseEntityBlock implements NetworkNode {

    public static final MapCodec<MeAtomicInterfaceBlock> CODEC = simpleCodec(MeAtomicInterfaceBlock::new);

    public MeAtomicInterfaceBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MeAtomicInterfaceBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, Ae2Content.INTERFACE_ENTITY.get(), MeAtomicInterfaceBlockEntity::serverTick);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (placer instanceof Player player && level.getBlockEntity(pos) instanceof MeAtomicInterfaceBlockEntity be) {
            be.setOwner(player.getUUID());
            be.managedNode().setOwningPlayer(player);
        }
    }

    /** Clique: mostra se está ligada ao AE2 e quantas receitas anuncia. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof MeAtomicInterfaceBlockEntity be) {
            boolean online = be.managedNode().isActive();
            var net = be.network();
            boolean storage = net != null && net.hasStorage();
            player.sendOverlayMessage(Component.translatable("message.atomcraft.me_interface_status",
                    Component.translatable(online ? "gui.atomcraft.yes" : "gui.atomcraft.no"),
                    Component.translatable(storage ? "gui.atomcraft.yes" : "gui.atomcraft.no"),
                    be.patterns().size(), be.pendingJobs()).withStyle(online && storage ? ChatFormatting.AQUA : ChatFormatting.RED));
        }
        return InteractionResult.SUCCESS;
    }
}
