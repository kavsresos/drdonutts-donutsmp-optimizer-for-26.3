package com.donutsmp.crystaloptimizer.packet.impl;

import com.donutsmp.crystaloptimizer.packet.ModPackets;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class OptOutAckPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<OptOutAckPacket> TYPE = new CustomPacketPayload.Type<>(ModPackets.id("opt_out_ack"));
    public static final OptOutAckPacket INSTANCE = new OptOutAckPacket();
    public static final StreamCodec<FriendlyByteBuf, OptOutAckPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    private OptOutAckPacket() {
    }

    @Override
    public CustomPacketPayload.Type<OptOutAckPacket> type() {
        return TYPE;
    }
}
