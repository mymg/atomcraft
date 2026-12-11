package com.atomcraft.network;

import com.atomcraft.AtomCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Cliente → servidor: muda a área do Reconstrutor Orgânico (índice 0–5 com +1/-1; 6 liga/desliga o holograma). */
public record ReconstructAreaPayload(BlockPos pos, int index, int delta) implements CustomPacketPayload {

    public static final Type<ReconstructAreaPayload> TYPE = new Type<>(AtomCraft.id("reconstruct_area"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ReconstructAreaPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ReconstructAreaPayload::pos,
            ByteBufCodecs.VAR_INT, ReconstructAreaPayload::index,
            ByteBufCodecs.VAR_INT, ReconstructAreaPayload::delta,
            ReconstructAreaPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
