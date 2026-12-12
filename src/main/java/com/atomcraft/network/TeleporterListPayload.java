package com.atomcraft.network;

import com.atomcraft.AtomCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.UUID;

/** Servidor → cliente: nome deste Teleporter e os destinos que o jogador pode usar, com o custo de cada um. */
public record TeleporterListPayload(int containerId, String name, boolean isPublic, List<Destination> destinations) implements CustomPacketPayload {

    public record Destination(UUID id, String name, Identifier dimension, BlockPos pos, String owner, boolean isPublic, long energy, int helium) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Destination> STREAM_CODEC = new StreamCodec<>() {
            @Override
            public Destination decode(RegistryFriendlyByteBuf buf) {
                return new Destination(UUIDUtil.STREAM_CODEC.decode(buf), buf.readUtf(64), Identifier.STREAM_CODEC.decode(buf),
                        BlockPos.STREAM_CODEC.decode(buf), buf.readUtf(64), buf.readBoolean(), buf.readVarLong(), buf.readVarInt());
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buf, Destination d) {
                UUIDUtil.STREAM_CODEC.encode(buf, d.id());
                buf.writeUtf(d.name(), 64);
                Identifier.STREAM_CODEC.encode(buf, d.dimension());
                BlockPos.STREAM_CODEC.encode(buf, d.pos());
                buf.writeUtf(d.owner(), 64);
                buf.writeBoolean(d.isPublic());
                buf.writeVarLong(d.energy());
                buf.writeVarInt(d.helium());
            }
        };
    }

    public static final Type<TeleporterListPayload> TYPE = new Type<>(AtomCraft.id("teleporter_list"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TeleporterListPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, TeleporterListPayload::containerId,
            ByteBufCodecs.stringUtf8(64), TeleporterListPayload::name,
            ByteBufCodecs.BOOL, TeleporterListPayload::isPublic,
            Destination.STREAM_CODEC.apply(ByteBufCodecs.list(1024)), TeleporterListPayload::destinations,
            TeleporterListPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
