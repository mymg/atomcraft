package com.atomcraft.endportal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Formato do portal: um anel retangular de Molduras Ender Antigas (todas com olho; cantos opcionais) em volta de
 * um espaço vazio. Em pé (como o portal do Nether): de 2×3 a 21×21 por dentro (moldura mínima 4×5).
 * Deitado (como o portal do Fim): de 2×2 a 21×21 por dentro.
 */
public final class EnderRiftShape {

    private static final int MAX = 21;

    private EnderRiftShape() {}

    /** Depois de encaixar um olho em {@code framePos}: procura um anel completo e abre o portal. */
    public static boolean tryOpen(Level level, BlockPos framePos) {
        // Eixo normal ao plano do portal: Z (em pé, ao longo de X), X (em pé, ao longo de Z) e Y (deitado)
        for (Direction.Axis normal : new Direction.Axis[]{Direction.Axis.Z, Direction.Axis.X, Direction.Axis.Y}) {
            for (Direction direction : Direction.values()) {
                if (direction.getAxis() == normal) continue;
                BlockPos start = framePos.relative(direction);
                if (!open(level.getBlockState(start))) continue;
                List<BlockPos> inside = flood(level, start, normal);
                if (inside != null && valid(level, inside, normal)) {
                    BlockState portal = ModEnderPortal.RIFT.get().defaultBlockState().setValue(EnderRiftBlock.AXIS, normal);
                    for (BlockPos pos : inside) level.setBlock(pos, portal, Block.UPDATE_CLIENTS);
                    level.playSound(null, framePos, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.0f, 1.0f);
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean open(BlockState state) {
        return state.isAir() || (state.canBeReplaced() && !(state.getBlock() instanceof EnderRiftBlock));
    }

    /** Espaço vazio ligado no plano (no máximo 21×21); null se escapar. */
    private static List<BlockPos> flood(Level level, BlockPos start, Direction.Axis normal) {
        List<BlockPos> result = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start);
        seen.add(start);
        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            result.add(pos);
            if (result.size() > MAX * MAX) return null;
            for (Direction direction : Direction.values()) {
                if (direction.getAxis() == normal) continue;
                BlockPos next = pos.relative(direction);
                if (seen.contains(next) || !open(level.getBlockState(next))) continue;
                seen.add(next);
                queue.add(next);
            }
        }
        return result;
    }

    /** O espaço é um retângulo do tamanho certo, e todo o contorno (menos cantos) é moldura com olho. */
    private static boolean valid(Level level, List<BlockPos> inside, Direction.Axis normal) {
        Direction.Axis u = normal == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
        Direction.Axis v = normal == Direction.Axis.Y ? Direction.Axis.Z : Direction.Axis.Y;
        int minU = Integer.MAX_VALUE, maxU = Integer.MIN_VALUE, minV = Integer.MAX_VALUE, maxV = Integer.MIN_VALUE;
        for (BlockPos pos : inside) {
            minU = Math.min(minU, pos.get(u)); maxU = Math.max(maxU, pos.get(u));
            minV = Math.min(minV, pos.get(v)); maxV = Math.max(maxV, pos.get(v));
        }
        int width = maxU - minU + 1, height = maxV - minV + 1;
        int minHeight = normal == Direction.Axis.Y ? 2 : 3;
        if (width < 2 || height < minHeight || width > MAX || height > MAX || inside.size() != width * height) return false;
        BlockPos any = inside.getFirst();
        for (int a = minU; a <= maxU; a++) {
            if (!frame(level, at(any, u, a, v, minV - 1)) || !frame(level, at(any, u, a, v, maxV + 1))) return false;
        }
        for (int b = minV; b <= maxV; b++) {
            if (!frame(level, at(any, u, minU - 1, v, b)) || !frame(level, at(any, u, maxU + 1, v, b))) return false;
        }
        return true;
    }

    private static boolean frame(Level level, BlockPos pos) {
        return EnderFrameBlock.hasEye(level.getBlockState(pos));
    }

    /** Posição no mesmo plano de {@code base}, com as coordenadas {@code u} e {@code v} trocadas. */
    private static BlockPos at(BlockPos base, Direction.Axis u, int uValue, Direction.Axis v, int vValue) {
        int x = base.getX(), y = base.getY(), z = base.getZ();
        if (u == Direction.Axis.X) x = uValue; else z = uValue;
        if (v == Direction.Axis.Y) y = vValue; else z = vValue;
        return new BlockPos(x, y, z);
    }
}
