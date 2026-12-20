package com.letitwalk.redstoneproxy.network;

import com.letitwalk.redstoneproxy.ModRegistry;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client -> server: changes the action assigned to one face of a placed proxy.
 */
public record ProxyFaceUpdatePayload(BlockPos pos, int face, int action) implements CustomPacketPayload {
    public static final Type<ProxyFaceUpdatePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(ModRegistry.MOD_ID, "proxy_face_update"));

    public static final StreamCodec<ByteBuf, ProxyFaceUpdatePayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeLong(payload.pos.asLong());
                buf.writeByte(payload.face);
                buf.writeByte(payload.action);
            },
            buf -> new ProxyFaceUpdatePayload(BlockPos.of(buf.readLong()), buf.readUnsignedByte(), buf.readUnsignedByte()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
