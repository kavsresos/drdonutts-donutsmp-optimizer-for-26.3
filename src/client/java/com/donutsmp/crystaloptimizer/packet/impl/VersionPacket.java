package com.donutsmp.crystaloptimizer.packet.impl;

import com.donutsmp.crystaloptimizer.packet.ModPackets;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record VersionPacket(int major, int minor, int patch, boolean snapshot) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<VersionPacket> TYPE = new CustomPacketPayload.Type<>(ModPackets.id("version"));
    public static final StreamCodec<FriendlyByteBuf, VersionPacket> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public void encode(FriendlyByteBuf buf, VersionPacket v) {
            buf.writeVarInt(v.major());
            buf.writeVarInt(v.minor());
            buf.writeVarInt(v.patch());
            buf.writeBoolean(v.snapshot());
        }

        @Override
        public VersionPacket decode(FriendlyByteBuf buf) {
            return new VersionPacket(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readBoolean());
        }
    };

    @Override
    public CustomPacketPayload.Type<VersionPacket> type() {
        return TYPE;
    }
}
