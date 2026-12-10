package com.atomcraft.network;

import com.atomcraft.AtomCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Cliente → servidor: escolhe o mob do Reconstrutor Orgânico (id do tipo; vazio limpa). */
public record ReconstructSelectPayload(BlockPos pos, String mob) implements CustomPacketPayload {

    public static final Type<ReconstructSelectPayload> TYPE = new Type<>(AtomCraft.id("reconstruct_select"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ReconstructSelectPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ReconstructSelectPayload::pos,
            ByteBufCodecs.STRING_UTF8, ReconstructSelectPayload::mob,
            ReconstructSelectPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
