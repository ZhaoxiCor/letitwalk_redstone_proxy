package com.letitwalk.redstoneproxy.network;

import com.letitwalk.redstoneproxy.ModRegistry;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server -> client: opens the proxy configuration screen, or refreshes an already open screen.
 */
public record ProxyConfigPayload(BlockPos pos, int[] faceActions, boolean openScreen) implements CustomPacketPayload {
    public static final Type<ProxyConfigPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(ModRegistry.MOD_ID, "proxy_config"));

    public static final StreamCodec<ByteBuf, ProxyConfigPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeLong(payload.pos.asLong());
                buf.writeBoolean(payload.openScreen);
                buf.writeByte(payload.faceActions.length);
                for (int action : payload.faceActions) {
                    buf.writeByte(action);
                }
            },
            buf -> {
                BlockPos pos = BlockPos.of(buf.readLong());
                boolean openScreen = buf.readBoolean();
                int count = buf.readUnsignedByte();
                int[] faceActions = new int[count];
                for (int i = 0; i < count; i++) {
                    faceActions[i] = buf.readUnsignedByte();
                }
                return new ProxyConfigPayload(pos, faceActions, openScreen);
            });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
