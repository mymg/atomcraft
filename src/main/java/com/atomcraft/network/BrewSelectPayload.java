package com.atomcraft.network;

import com.atomcraft.AtomCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Cliente → servidor: escolhe a poção da Máquina de Poções (id da poção + 1 e forma; 0 limpa). */
public record BrewSelectPayload(BlockPos pos, int potion, int form) implements CustomPacketPayload {

    public static final Type<BrewSelectPayload> TYPE = new Type<>(AtomCraft.id("brew_select"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BrewSelectPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, BrewSelectPayload::pos,
            ByteBufCodecs.VAR_INT, BrewSelectPayload::potion,
            ByteBufCodecs.VAR_INT, BrewSelectPayload::form,
            BrewSelectPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
