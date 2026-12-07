package com.atomcraft.storage;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Marca blocos que fazem parte da rede de elementos: cabos, Drives e máquinas.
 * Blocos marcados que se encostam ficam conectados.
 */
public interface NetworkNode {

    /** Se este estado do bloco conecta na rede (as máquinas de 2 blocos só conectam pela metade de baixo). */
    default boolean isNetworkNode(BlockState state) {
        return true;
    }

    /** Se aceita cabo/conexão por este lado (ex.: a Bomba só pelas laterais esquerda e direita). */
    default boolean connectsOn(BlockState state, Direction side) {
        return true;
    }

    /** Outros nós ligados a este sem se encostar (ex.: pontos de conexão de um multibloco → controlador). */
    default java.util.Collection<net.minecraft.core.BlockPos> linkedNodes(net.minecraft.world.level.Level level,
            net.minecraft.core.BlockPos pos, BlockState state) {
        return java.util.List.of();
    }

    static boolean connects(BlockState state) {
        return state.getBlock() instanceof NetworkNode node && node.isNetworkNode(state);
    }

    /** Conecta na rede pelo lado {@code side} (o lado do próprio bloco voltado para o vizinho). */
    static boolean connects(BlockState state, Direction side) {
        return state.getBlock() instanceof NetworkNode node && node.isNetworkNode(state) && node.connectsOn(state, side);
    }

    /** Um bloco que não é nó (ex.: origem da busca) não restringe lados; um nó só sai pelos lados que aceita. */
    static boolean leaves(BlockState state, Direction side) {
        return !(state.getBlock() instanceof NetworkNode node) || node.connectsOn(state, side);
    }
}
