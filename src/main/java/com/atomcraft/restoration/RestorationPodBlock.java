package com.atomcraft.restoration;

import com.atomcraft.block.MachineBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * Cápsula de Restauração: máquina de 3×3×3. O bloco do meio da base é o controlador (block entity, modelo
 * GeckoLib inteiro); os outros 26 só ocupam o espaço, repassam cliques e ligam cabos até o controlador.
 * <p>
 * Partes: {@code part} = (dx+1) + 3·(dz+1) + 9·dy, com dx, dz em −1..1 e dy em 0..2; o controlador é a parte 4.
 */
public class RestorationPodBlock extends MachineBlock {

    public static final MapCodec<RestorationPodBlock> CODEC = simpleCodec(RestorationPodBlock::new);
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 26);
    public static final int CONTROLLER = 4;

    public RestorationPodBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(PART, CONTROLLER));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(PART);
    }

    public static boolean isController(BlockState state) {
        return state.getValue(PART) == CONTROLLER;
    }

    /** Posição do controlador a partir de uma parte. */
    public static BlockPos controllerOf(BlockPos pos, BlockState state) {
        int part = state.getValue(PART);
        int dx = part % 3 - 1, dz = (part / 3) % 3 - 1, dy = part / 9;
        return pos.offset(-dx, -dy, -dz);
    }

    private static int partIndex(int dx, int dy, int dz) {
        return (dx + 1) + 3 * (dz + 1) + 9 * dy;
    }

    /** Só coloca se o espaço 3×3×3 (o bloco clicado é o meio da base) estiver livre. */
    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos center = context.getClickedPos();
        if (center.getY() + 2 > level.getMaxY()) return null;
        for (int dy = 0; dy <= 2; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    if (!level.getBlockState(center.offset(dx, dy, dz)).canBeReplaced(context)) return null;
                }
            }
        }
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : state.setValue(PART, CONTROLLER);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        placeParts(level, pos, state);
        if (!level.isClientSide() && placer instanceof Player player && level.getBlockEntity(pos) instanceof RestorationPodBlockEntity pod) {
            pod.link(player);
        }
    }

    /** Coloca as 26 partes em volta do controlador (também usado pela vitrine e pelos testes). */
    public static void placeParts(Level level, BlockPos controller, BlockState state) {
        for (int dy = 0; dy <= 2; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    level.setBlock(controller.offset(dx, dy, dz), state.setValue(PART, partIndex(dx, dy, dz)), Block.UPDATE_ALL);
                }
            }
        }
    }

    /** Uma parte some se o controlador não existir mais (o sumiço passa de vizinho em vizinho). */
    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
                                     BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (!isController(state)) {
            BlockState controller = level.getBlockState(controllerOf(pos, state));
            if (!controller.is(this) || !isController(controller)) return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    /** Quebrar qualquer parte quebra a máquina (o controlador solta o item). */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && !isController(state)) {
            BlockPos controllerPos = controllerOf(pos, state);
            BlockState controller = level.getBlockState(controllerPos);
            if (controller.is(this) && isController(controller)) {
                if (player.isCreative()) {
                    level.setBlock(controllerPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                } else {
                    level.destroyBlock(controllerPos, true, player);
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!isController(state)) {
            BlockPos controllerPos = controllerOf(pos, state);
            BlockState controller = level.getBlockState(controllerPos);
            return controller.is(this) ? super.useWithoutItem(controller, level, controllerPos, player, hit) : InteractionResult.PASS;
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    /** O modelo é desenhado pelo GeckoLib no controlador. */
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    /** Todas as partes ligam na rede de elementos (cabos encostam em qualquer lado e chegam ao controlador). */
    @Override
    public boolean isNetworkNode(BlockState state) {
        return true;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isController(state) ? new RestorationPodBlockEntity(pos, state) : null;
    }
}
