package com.atomcraft.network;

import com.atomcraft.AtomCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Cliente → servidor: ajuste feito no Terminal de Elementos. {@code RESERVE}: elemento {@code index}
 * com reserva {@code amount}; {@code PRIORITY}: máquina em {@code target} com prioridade {@code index}.
 */
public record TerminalActionPayload(BlockPos terminal, int action, BlockPos target, int index, long amount) implements CustomPacketPayload {

    public static final int RESERVE = 0, PRIORITY = 1;

    public static final Type<TerminalActionPayload> TYPE = new Type<>(AtomCraft.id("terminal_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TerminalActionPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, TerminalActionPayload::terminal,
            ByteBufCodecs.VAR_INT, TerminalActionPayload::action,
            BlockPos.STREAM_CODEC, TerminalActionPayload::target,
            ByteBufCodecs.VAR_INT, TerminalActionPayload::index,
            ByteBufCodecs.VAR_LONG, TerminalActionPayload::amount,
            TerminalActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
