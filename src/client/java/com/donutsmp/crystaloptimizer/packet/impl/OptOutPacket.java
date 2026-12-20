package com.donutsmp.crystaloptimizer.packet.impl;

import com.donutsmp.crystaloptimizer.packet.ModPackets;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class OptOutPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<OptOutPacket> TYPE = new CustomPacketPayload.Type<>(ModPackets.id("opt_out"));
    public static final OptOutPacket INSTANCE = new OptOutPacket();
    public static final StreamCodec<FriendlyByteBuf, OptOutPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    private OptOutPacket() {
    }

    @Override
    public CustomPacketPayload.Type<OptOutPacket> type() {
        return TYPE;
    }
}
