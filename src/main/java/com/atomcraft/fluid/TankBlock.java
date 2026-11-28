package com.atomcraft.fluid;

import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import org.jspecify.annotations.Nullable;

/**
 * Tanque de Fluidos (4 níveis). Clique com balde/tanque para encher ou esvaziar; sem item, mostra o conteúdo.
 * Cada lado com um cano ligado mostra o conector (propriedades north/south/east/west/up/down).
 */
public class TankBlock extends BaseEntityBlock {

    public static final Map<Direction, BooleanProperty> CONNECTORS = new EnumMap<>(Direction.class);

    static {
        for (Direction direction : Direction.values()) {
            CONNECTORS.put(direction, BooleanProperty.create(direction.getSerializedName()));
        }
    }

    private final FluidTier tier;

    public TankBlock(FluidTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
        BlockState state = stateDefinition.any();
        for (BooleanProperty property : CONNECTORS.values()) state = state.setValue(property, false);
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        CONNECTORS.values().forEach(builder::add);
    }

    /** Há um cano com braço apontando para este lado do tanque? */
    public static boolean pipeOn(BlockState neighbor, Direction sideOfTank) {
        return neighbor.getBlock() instanceof PipeBlock && PipeBlock.side(neighbor, sideOfTank.getOpposite()).hasArm();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction direction : Direction.values()) {
            state = state.setValue(CONNECTORS.get(direction),
                    pipeOn(context.getLevel().getBlockState(context.getClickedPos().relative(direction)), direction));
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        return state.setValue(CONNECTORS.get(direction), pipeOn(neighborState, direction));
    }

    public FluidTier tier() {
        return tier;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(properties -> new TankBlock(tier, properties));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TankBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        // Tanque em modo bloco na mão: deixa colocar outro tanque em cima
        if (stack.getItem() instanceof TankItem && !TankItem.bucketMode(stack)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection())) return InteractionResult.SUCCESS;
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof TankBlockEntity tank) {
            player.sendOverlayMessage(describe(tank.tank()));
        }
        return InteractionResult.SUCCESS;
    }

    public static Component describe(FluidTank tank) {
        if (tank.isEmpty()) {
            return Component.translatable("message.atomcraft.tank_empty", String.format("%,d", tank.capacity())).withStyle(ChatFormatting.GRAY);
        }
        return Component.translatable("message.atomcraft.tank_contents", tank.resource().getHoverName(),
                String.format("%,d", tank.amount()), String.format("%,d", tank.capacity())).withStyle(ChatFormatting.AQUA);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) return null;
        return (tickLevel, tickPos, tickState, blockEntity) -> {
            if (blockEntity instanceof TankBlockEntity tank) tank.serverTick();
        };
    }
}
