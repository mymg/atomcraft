package com.atomcraft.block;

import com.atomcraft.block.entity.ReplicatorBlockEntity;
import com.atomcraft.replication.QuantumPart;
import com.atomcraft.storage.NetworkNode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * Peça da estrutura do Replicador Quântico (carcaça, vidro ou núcleo).
 * <p>
 * Com a estrutura formada, as três carcaças do meio das faces da camada de baixo (onde o modelo tem os
 * conectores) viram pontos de conexão: aceitam Cabo Atômico, canos de energia e de itens pelo lado de fora
 * e repassam tudo para o controlador. O lado de fora fica guardado no estado ({@link #PORT}).
 */
public class QuantumPartBlock extends StructurePartBlock implements NetworkNode {

    public enum PortFace implements StringRepresentable {
        NONE(null), NORTH(Direction.NORTH), EAST(Direction.EAST), SOUTH(Direction.SOUTH), WEST(Direction.WEST);

        private final @Nullable Direction direction;

        PortFace(@Nullable Direction direction) {
            this.direction = direction;
        }

        public @Nullable Direction direction() {
            return direction;
        }

        public static PortFace of(Direction direction) {
            return switch (direction) {
                case NORTH -> NORTH;
                case EAST -> EAST;
                case SOUTH -> SOUTH;
                case WEST -> WEST;
                default -> NONE;
            };
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    public static final EnumProperty<PortFace> PORT = EnumProperty.create("port", PortFace.class);

    private final QuantumPart part;

    public QuantumPartBlock(QuantumPart part, Properties properties) {
        super(properties);
        this.part = part;
        registerDefaultState(defaultBlockState().setValue(PORT, PortFace.NONE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(PORT);
    }

    public QuantumPart part() {
        return part;
    }

    /** Lado de fora deste ponto de conexão, ou null se não for um. */
    public static @Nullable Direction portSide(BlockState state) {
        return state.getBlock() instanceof QuantumPartBlock && state.hasProperty(PORT) ? state.getValue(PORT).direction() : null;
    }

    @Override
    public boolean isNetworkNode(BlockState state) {
        return portSide(state) != null;
    }

    @Override
    public boolean connectsOn(BlockState state, Direction side) {
        return side == portSide(state);
    }

    /** Controlador formado deste ponto de conexão, ou null. */
    public static @Nullable ReplicatorBlockEntity controllerOf(BlockGetter level, BlockPos pos, BlockState state) {
        Direction out = portSide(state);
        if (out == null) return null;
        // O ponto fica no meio de uma face: o centro da camada de baixo está atrás dele e o controlador encosta no centro.
        BlockPos center = pos.relative(out.getOpposite());
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (level.getBlockEntity(center.relative(direction)) instanceof ReplicatorBlockEntity replicator
                    && replicator.isFormed() && replicator.ports().contains(pos)) {
                return replicator;
            }
        }
        return null;
    }

    /** Liga o ponto de conexão ao controlador na busca da rede. */
    @Override
    public java.util.Collection<BlockPos> linkedNodes(Level level, BlockPos pos, BlockState state) {
        ReplicatorBlockEntity replicator = controllerOf(level, pos, state);
        return replicator == null ? java.util.List.of() : java.util.List.of(replicator.getBlockPos());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (portSide(state) == null) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        ReplicatorBlockEntity replicator = controllerOf(level, pos, state);
        if (replicator == null) return InteractionResult.PASS;
        if (player instanceof ServerPlayer serverPlayer) serverPlayer.openMenu(replicator);
        return InteractionResult.SUCCESS;
    }

    /** Marca (ou desmarca, com {@code null}) o lado de fora de um ponto de conexão. */
    public static void setPort(Level level, BlockPos pos, @Nullable Direction out) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof QuantumPartBlock)) return;
        PortFace face = out == null ? PortFace.NONE : PortFace.of(out);
        if (state.getValue(PORT) != face) level.setBlock(pos, state.setValue(PORT, face), Block.UPDATE_ALL);
    }
}
