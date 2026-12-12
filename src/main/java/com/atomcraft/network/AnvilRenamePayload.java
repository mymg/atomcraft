package com.atomcraft.network;

import com.atomcraft.AtomCraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Cliente → servidor: nome digitado na Bigorna Elétrica (o pacote de renomear da vanilla só vale para a bigorna vanilla). */
public record AnvilRenamePayload(String name) implements CustomPacketPayload {

    public static final Type<AnvilRenamePayload> TYPE = new Type<>(AtomCraft.id("anvil_rename"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AnvilRenamePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(64), AnvilRenamePayload::name, AnvilRenamePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
