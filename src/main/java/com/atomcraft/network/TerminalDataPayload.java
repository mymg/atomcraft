package com.atomcraft.network;

import com.atomcraft.AtomCraft;
import com.atomcraft.chemistry.Composition;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.block.Block;

import java.util.List;

/** Servidor → cliente: reservas e máquinas conectadas, para o Terminal de Elementos aberto. */
public record TerminalDataPayload(int containerId, Composition reserves, List<Entry> machines) implements CustomPacketPayload {

    /** Uma máquina da rede: posição, bloco (nome e ícone), status, prioridade. */
    public record Entry(BlockPos pos, Block block, int status, int priority) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, Entry::pos,
                ByteBufCodecs.registry(Registries.BLOCK), Entry::block,
                ByteBufCodecs.VAR_INT, Entry::status,
                ByteBufCodecs.VAR_INT, Entry::priority,
                Entry::new);
    }

    public static final Type<TerminalDataPayload> TYPE = new Type<>(AtomCraft.id("terminal_data"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TerminalDataPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, TerminalDataPayload::containerId,
            Composition.STREAM_CODEC, TerminalDataPayload::reserves,
            Entry.STREAM_CODEC.apply(ByteBufCodecs.list(512)), TerminalDataPayload::machines,
            TerminalDataPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
