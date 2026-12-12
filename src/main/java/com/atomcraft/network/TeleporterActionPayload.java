package com.atomcraft.network;

import com.atomcraft.AtomCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

/** Cliente → servidor: renomear, trocar público/privado ou teleportar para {@code target}. */
public record TeleporterActionPayload(BlockPos pos, int action, String text, UUID target) implements CustomPacketPayload {

    public static final int RENAME = 0, TOGGLE_PUBLIC = 1, TELEPORT = 2;
    public static final UUID NONE = new UUID(0, 0);

    public static final Type<TeleporterActionPayload> TYPE = new Type<>(AtomCraft.id("teleporter_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TeleporterActionPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, TeleporterActionPayload::pos,
            ByteBufCodecs.VAR_INT, TeleporterActionPayload::action,
            ByteBufCodecs.stringUtf8(64), TeleporterActionPayload::text,
            UUIDUtil.STREAM_CODEC, TeleporterActionPayload::target,
            TeleporterActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
