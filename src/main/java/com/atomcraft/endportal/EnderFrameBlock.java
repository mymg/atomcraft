package com.atomcraft.endportal;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

/**
 * Moldura Ender Antiga: como a moldura do portal do Fim, mas pode ser quebrada e levada para casa. Fica virada
 * para quem a coloca (como um ejetor), então serve para portais em pé ou deitados. Com um Olho do Ender
 * (clique com ele), e quando todas as molduras de um anel estiverem com olho, o portal abre ({@link EnderRiftShape}).
 */
public class EnderFrameBlock extends Block {

    public static final MapCodec<EnderFrameBlock> CODEC = simpleCodec(EnderFrameBlock::new);
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
    public static final BooleanProperty EYE = BlockStateProperties.EYE;

    private static final Map<Direction, VoxelShape> FRAME = new EnumMap<>(Direction.class);
    private static final Map<Direction, VoxelShape> WITH_EYE = new EnumMap<>(Direction.class);

    static {
        for (Direction facing : Direction.values()) {
            // A face com o encaixe do olho aponta para "facing": a base tem 13 px e o olho mais 3 px
            VoxelShape base = box(facing, 0, 13, 0, 16);
            FRAME.put(facing, base);
            WITH_EYE.put(facing, Shapes.or(base, box(facing, 13, 16, 4, 12)));
        }
    }

    /** Caixa que vai de {@code from} a {@code to} px na direção de {@code facing} e de {@code lo} a {@code hi} nos outros eixos. */
    private static VoxelShape box(Direction facing, double from, double to, double lo, double hi) {
        double a = facing.getAxisDirection() == Direction.AxisDirection.POSITIVE ? from : 16 - to;
        double b = facing.getAxisDirection() == Direction.AxisDirection.POSITIVE ? to : 16 - from;
        return switch (facing.getAxis()) {
            case X -> Block.box(a, lo, lo, b, hi, hi);
            case Y -> Block.box(lo, a, lo, hi, b, hi);
            case Z -> Block.box(lo, lo, a, hi, hi, b);
        };
    }

    public EnderFrameBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP).setValue(EYE, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, EYE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return (state.getValue(EYE) ? WITH_EYE : FRAME).get(state.getValue(FACING));
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    public static boolean hasEye(BlockState state) {
        return state.getBlock() instanceof EnderFrameBlock && state.getValue(EYE);
    }

    /** Clique com um Olho do Ender numa moldura vazia: encaixa o olho e tenta abrir o portal. */
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.ENDER_EYE) || state.getValue(EYE)) return super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (!level.isClientSide()) {
            insertEye(level, pos, state);
            stack.consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }

    /** Encaixa o olho (sem gastar item) e tenta abrir o portal. Devolve se abriu. */
    public static boolean insertEye(Level level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(EYE, true), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 1.0f, 1.0f);
        return EnderRiftShape.tryOpen(level, pos);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return state.getValue(EYE) ? 15 : 0;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}
