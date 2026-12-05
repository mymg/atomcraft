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
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * Cápsula de Restauração: máquina de 3×3×3. O bloco do meio da base é o controlador (block entity, modelo
 * GeckoLib inteiro); os outros 26 só ocupam o espaço, repassam cliques e ligam cabos até o controlador.
 * <p>
 * Partes: {@code part} = (dx+1) + 3·(dz+1) + 9·dy, com dx, dz em −1..1 e dy em 0..2 (no mundo); o controlador é a parte 4.
 * <p>
 * O modelo olha para o norte (−z do Blockbench) e gira com {@code facing}. A colisão de cada bloco vem do modelo
 * ({@link RestorationPodShapes}, gerado por tools/geo_shapes.py). Cabos só ligam nos três soquetes da camada de baixo
 * (grupos socket_W, socket_E e socket_S do modelo), pelo lado de fora.
 */
public class RestorationPodBlock extends MachineBlock {

    public static final MapCodec<RestorationPodBlock> CODEC = simpleCodec(RestorationPodBlock::new);
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 26);
    public static final int CONTROLLER = 4;

    /** Soquete de cabo: bloco do modelo (mx, mz) na camada de baixo e o lado de fora (com o modelo olhando para o norte). */
    public record Socket(String bone, int mx, int mz, Direction side) {
        public int dx(Direction facing) {
            return rotX(mx, mz, facing);
        }

        public int dz(Direction facing) {
            return rotZ(mx, mz, facing);
        }

        public Direction side(Direction facing) {
            return rotate(side, facing);
        }
    }

    public static final List<Socket> SOCKETS = List.of(
            new Socket("socket_W", -1, 0, Direction.WEST),
            new Socket("socket_E", 1, 0, Direction.EAST),
            new Socket("socket_S", 0, 1, Direction.SOUTH));

    private static final Map<Direction, VoxelShape[]> SHAPES = new EnumMap<>(Direction.class);

    /** Gira (x, z) do modelo (olhando para o norte) para o mundo. */
    static int rotX(int x, int z, Direction facing) {
        return switch (facing) {
            case SOUTH -> -x;
            case EAST -> -z;
            case WEST -> z;
            default -> x;
        };
    }

    static int rotZ(int x, int z, Direction facing) {
        return switch (facing) {
            case SOUTH -> -z;
            case EAST -> x;
            case WEST -> -x;
            default -> z;
        };
    }

    static Direction rotate(Direction direction, Direction facing) {
        if (direction.getAxis().isVertical()) return direction;
        Direction result = direction;
        int steps = switch (facing) {
            case EAST -> 1;
            case SOUTH -> 2;
            case WEST -> 3;
            default -> 0;
        };
        for (int i = 0; i < steps; i++) result = result.getClockWise();
        return result;
    }

    /** Colisão de uma parte no mundo: as caixas do bloco do modelo correspondente, giradas. */
    private static VoxelShape shapeFor(Direction facing, int part) {
        VoxelShape[] cache = SHAPES.computeIfAbsent(facing, f -> new VoxelShape[27]);
        if (cache[part] == null) {
            int dx = part % 3 - 1, dz = (part / 3) % 3 - 1, dy = part / 9;
            // bloco do modelo = giro inverso do bloco do mundo
            Direction back = facing.getAxis().isHorizontal() ? switch (facing) {
                case EAST -> Direction.WEST;
                case WEST -> Direction.EAST;
                default -> facing;
            } : Direction.NORTH;
            int mx = rotX(dx, dz, back), mz = rotZ(dx, dz, back);
            VoxelShape shape = Shapes.empty();
            for (double[] b : RestorationPodShapes.BOXES[(mx + 1) + 3 * (mz + 1) + 9 * dy]) {
                // gira a caixa dentro do bloco (em torno do centro 8, 8)
                double x1 = b[0] - 8, z1 = b[2] - 8, x2 = b[3] - 8, z2 = b[5] - 8;
                double ax = rotXd(x1, z1, facing), az = rotZd(x1, z1, facing), bx = rotXd(x2, z2, facing), bz = rotZd(x2, z2, facing);
                shape = Shapes.or(shape, Block.box(Math.min(ax, bx) + 8, b[1], Math.min(az, bz) + 8, Math.max(ax, bx) + 8, b[4], Math.max(az, bz) + 8));
            }
            cache[part] = shape.optimize();
        }
        return cache[part];
    }

    private static double rotXd(double x, double z, Direction facing) {
        return switch (facing) {
            case SOUTH -> -x;
            case EAST -> -z;
            case WEST -> z;
            default -> x;
        };
    }

    private static double rotZd(double x, double z, Direction facing) {
        return switch (facing) {
            case SOUTH -> -z;
            case EAST -> x;
            case WEST -> -x;
            default -> z;
        };
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state.getValue(FACING), state.getValue(PART));
    }

    /** Altura (em blocos) da plataforma onde o jogador renasce, dentro da cápsula. */
    public static double platformHeight(BlockState controller) {
        return shapeFor(controller.getValue(FACING), CONTROLLER).max(Direction.Axis.Y);
    }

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

    /** Todas as partes fazem parte da rede (ligam entre si e levam até o controlador). */
    @Override
    public boolean isNetworkNode(BlockState state) {
        return true;
    }

    /** Por dentro, as partes se ligam em qualquer lado; por fora, só os três soquetes aceitam cabo. */
    @Override
    public boolean connectsOn(BlockState state, Direction side) {
        int part = state.getValue(PART);
        int dx = part % 3 - 1, dz = (part / 3) % 3 - 1, dy = part / 9;
        int nx = dx + side.getStepX(), ny = dy + side.getStepY(), nz = dz + side.getStepZ();
        if (Math.abs(nx) <= 1 && Math.abs(nz) <= 1 && ny >= 0 && ny <= 2) return true;
        if (dy != 0) return false;
        Direction facing = state.getValue(FACING);
        for (Socket socket : SOCKETS) {
            if (socket.dx(facing) == dx && socket.dz(facing) == dz && socket.side(facing) == side) return true;
        }
        return false;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isController(state) ? new RestorationPodBlockEntity(pos, state) : null;
    }
}
