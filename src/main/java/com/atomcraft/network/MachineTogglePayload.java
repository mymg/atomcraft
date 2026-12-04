package com.atomcraft.network;

import com.atomcraft.AtomCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Cliente → servidor: ligar/desligar ({@link #POWER}), modo de redstone ({@link #REDSTONE}) ou "remover fontes" da Bomba ({@link #PUMP_CLEAR}). */
public record MachineTogglePayload(BlockPos pos, int action) implements CustomPacketPayload {

    public static final int POWER = 0, REDSTONE = 1, PUMP_CLEAR = 2, POD_LINK = 3;

    public static final Type<MachineTogglePayload> TYPE = new Type<>(AtomCraft.id("machine_toggle"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MachineTogglePayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, MachineTogglePayload::pos,
            net.minecraft.network.codec.ByteBufCodecs.VAR_INT, MachineTogglePayload::action,
            MachineTogglePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
