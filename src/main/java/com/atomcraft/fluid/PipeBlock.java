package com.atomcraft.fluid;

import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tubo (fluido, energia ou itens; 4 níveis). Liga-se a tubos do mesmo tipo e nível e a qualquer bloco que
 * tenha o que ele transporta (tanques, máquinas, baús, outros mods). Cada lado ligado a um bloco entrega a ele;
 * com agachado + mão vazia no lado, o modo vira "puxar" (tira do bloco) e depois "desligado".
 * Aceita Façade (fica com a aparência de outro bloco); agachado + mão vazia tira a Façade.
 */
public class PipeBlock extends BaseEntityBlock implements RatedTransport {

    public static final Map<Direction, EnumProperty<PipeConnection>> PROPERTIES = new EnumMap<>(Direction.class);

    static {
        for (Direction direction : Direction.values()) {
            PROPERTIES.put(direction, EnumProperty.create(direction.getSerializedName(), PipeConnection.class));
        }
    }

    // Mesmas medidas dos modelos. Cano de fluido: núcleo de 5 px, braço de 4 px com o aro de 5 px na ponta;
    // conduíte (energia): 4 px em tudo; tubo de itens: 6 px em tudo.
    private static VoxelShape cube(double min, double max) {
        return Block.box(min, min, min, max, max, max);
    }

    /** Braço de largura {@code min..max} que sai da face {@code direction} e entra {@code depth} px no bloco. */
    private static VoxelShape arm(Direction direction, double min, double max, double depth) {
        double lo = 0, hi = depth;
        return switch (direction) {
            case NORTH -> Block.box(min, min, lo, max, max, hi);
            case SOUTH -> Block.box(min, min, 16 - hi, max, max, 16 - lo);
            case WEST -> Block.box(lo, min, min, hi, max, max);
            case EAST -> Block.box(16 - hi, min, min, 16 - lo, max, max);
            case DOWN -> Block.box(min, lo, min, max, hi, max);
            case UP -> Block.box(min, 16 - hi, min, max, 16 - lo, max);
        };
    }

    /** Braços até o núcleo (que começa em {@code core} px); com aro de 0,5 px na ponta se {@code rimMax > max}. */
    private static Map<Direction, VoxelShape> arms(double core, double min, double max, double rimMin, double rimMax) {
        Map<Direction, VoxelShape> arms = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            VoxelShape shape = arm(direction, min, max, core);
            if (rimMax > max) shape = Shapes.or(shape, arm(direction, rimMin, rimMax, 0.5));
            arms.put(direction, shape);
        }
        return arms;
    }

    private static final Map<PipeType, VoxelShape> CORES = new EnumMap<>(Map.of(
            PipeType.FLUID, cube(5.5, 10.5), PipeType.ENERGY, cube(6, 10), PipeType.ITEM, cube(5, 11)));
    private static final Map<PipeType, Map<Direction, VoxelShape>> ARMS = new EnumMap<>(Map.of(
            PipeType.FLUID, arms(5.5, 6, 10, 5.5, 10.5), PipeType.ENERGY, arms(6, 6, 10, 6, 10), PipeType.ITEM, arms(5, 5, 11, 5, 11)));
    private final Map<BlockState, VoxelShape> shapeCache = new ConcurrentHashMap<>();

    private final PipeType type;
    private final FluidTier tier;

    public PipeBlock(PipeType type, FluidTier tier, Properties properties) {
        super(properties);
        this.type = type;
        this.tier = tier;
        BlockState state = stateDefinition.any();
        for (EnumProperty<PipeConnection> property : PROPERTIES.values()) state = state.setValue(property, PipeConnection.NONE);
        registerDefaultState(state);
    }

    @Override
    public int transferRate() {
        return type.displayRate(tier);
    }

    @Override
    public String transferUnitKey() {
        return type.unitKey();
    }

    public PipeType type() {
        return type;
    }

    public FluidTier tier() {
        return tier;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(properties -> new PipeBlock(type, tier, properties));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        PROPERTIES.values().forEach(builder::add);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PipeBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    public static PipeConnection side(BlockState state, Direction direction) {
        return state.getValue(PROPERTIES.get(direction));
    }

    // ----- Conexões -----

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return connections(context.getLevel(), context.getClickedPos(), defaultBlockState());
    }

    private BlockState connections(LevelReader level, BlockPos pos, BlockState state) {
        for (Direction direction : Direction.values()) {
            state = state.setValue(PROPERTIES.get(direction), connectionFor(level, pos, direction, side(state, direction)));
        }
        return state;
    }

    /** Como fica o lado {@code direction}, mantendo o que o jogador escolheu (puxar / desligado). */
    private PipeConnection connectionFor(LevelReader level, BlockPos pos, Direction direction, PipeConnection current) {
        if (current == PipeConnection.DISABLED) return PipeConnection.DISABLED;
        BlockPos neighborPos = pos.relative(direction);
        BlockState neighbor = level.getBlockState(neighborPos);
        if (neighbor.getBlock() instanceof PipeBlock pipe) {
            if (pipe.tier != tier || pipe.type != type) return PipeConnection.NONE;
            return side(neighbor, direction.getOpposite()) == PipeConnection.DISABLED ? PipeConnection.NONE : PipeConnection.NORMAL;
        }
        if (level instanceof Level world && type.accepts(world, neighborPos, direction.getOpposite())) {
            return current == PipeConnection.PULL ? PipeConnection.PULL : PipeConnection.NORMAL;
        }
        return PipeConnection.NONE;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        return state.setValue(PROPERTIES.get(direction), connectionFor(level, pos, direction, side(state, direction)));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   net.minecraft.world.level.redstone.@Nullable Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
        if (level.isClientSide()) return;
        BlockState updated = connections(level, pos, state);
        if (updated != state) level.setBlock(pos, updated, Block.UPDATE_ALL);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level.isClientSide()) return;
        PipeNetwork.invalidateAround(level, pos);
        if (oldState.getBlock() != this) {
            // Colocado por código (estrutura, comando): calcula as conexões agora
            BlockState updated = connections(level, pos, state);
            if (updated != state) level.setBlock(pos, updated, Block.UPDATE_ALL);
        }
    }

    // ----- Interação: agachado + mão vazia troca o modo do lado clicado -----

    /** Segurando uma Façade, o clique vai para o item (aplica a Façade). */
    @Override
    protected InteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof com.atomcraft.facade.FacadeItem) return InteractionResult.PASS;
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (com.atomcraft.facade.FacadeHolder.tryRemove(level, pos, player)) return InteractionResult.SUCCESS;
        Direction direction = clickedSide(pos, hit);
        if (!player.isSecondaryUseActive()) {
            if (!level.isClientSide()) {
                player.sendOverlayMessage(Component.translatable("message.atomcraft.pipe_info",
                        Component.translatable("pipe_mode.atomcraft." + side(state, direction).getSerializedName()),
                        Component.translatable("direction.atomcraft." + direction.getSerializedName()),
                        rateLine()).withStyle(ChatFormatting.AQUA));
            }
            return InteractionResult.SUCCESS;
        }
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        PipeConnection current = side(state, direction);
        boolean pipeNeighbor = level.getBlockState(pos.relative(direction)).getBlock() instanceof PipeBlock;
        PipeConnection next = switch (current) {
            case NORMAL -> pipeNeighbor ? PipeConnection.DISABLED : PipeConnection.PULL;
            case PULL, NONE -> PipeConnection.DISABLED;
            case DISABLED -> PipeConnection.NORMAL;
        };
        BlockState updated = state.setValue(PROPERTIES.get(direction), next);
        if (next == PipeConnection.NORMAL) {
            updated = updated.setValue(PROPERTIES.get(direction), connectionFor(level, pos, direction, PipeConnection.NORMAL));
        }
        level.setBlock(pos, updated, Block.UPDATE_ALL);
        // O cano vizinho também precisa reconectar (ou desconectar)
        BlockPos neighborPos = pos.relative(direction);
        BlockState neighbor = level.getBlockState(neighborPos);
        if (neighbor.getBlock() instanceof PipeBlock neighborPipe) {
            BlockState refreshed = neighborPipe.connections(level, neighborPos, neighbor);
            if (refreshed != neighbor) level.setBlock(neighborPos, refreshed, Block.UPDATE_ALL);
        }
        player.sendOverlayMessage(Component.translatable("message.atomcraft.pipe_mode",
                Component.translatable("direction.atomcraft." + direction.getSerializedName()),
                Component.translatable("pipe_mode.atomcraft." + side(updated, direction).getSerializedName())).withStyle(ChatFormatting.AQUA));
        level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.3f, 1.2f);
        return InteractionResult.SUCCESS;
    }

    /** Lado do cano que o jogador mirou: o braço sob a mira, ou a face clicada do núcleo. */
    public static Direction clickedSide(BlockPos pos, BlockHitResult hit) {
        Vec3 rel = hit.getLocation().subtract(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        double ax = Math.abs(rel.x), ay = Math.abs(rel.y), az = Math.abs(rel.z);
        double max = Math.max(ax, Math.max(ay, az));
        if (max < 0.16) return hit.getDirection();
        if (max == ax) return rel.x > 0 ? Direction.EAST : Direction.WEST;
        if (max == ay) return rel.y > 0 ? Direction.UP : Direction.DOWN;
        return rel.z > 0 ? Direction.SOUTH : Direction.NORTH;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (com.atomcraft.facade.FacadeHolder.covered(level, pos)) return Shapes.block();
        return shapeCache.computeIfAbsent(state, s -> {
            VoxelShape shape = CORES.get(type);
            for (Direction direction : Direction.values()) {
                if (side(s, direction).hasArm()) shape = Shapes.or(shape, ARMS.get(type).get(direction));
            }
            return shape;
        });
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) return null;
        return (tickLevel, tickPos, tickState, blockEntity) -> {
            if (blockEntity instanceof PipeBlockEntity pipe) pipe.serverTick();
        };
    }
}
