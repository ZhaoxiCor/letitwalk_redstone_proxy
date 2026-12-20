package com.letitwalk.redstoneproxy.network;

import com.letitwalk.redstoneproxy.ProxyAction;
import com.letitwalk.redstoneproxy.ProxyFace;
import com.letitwalk.redstoneproxy.WalkerRedstoneProxyBlockEntity;
import com.letitwalk.redstoneproxy.client.WalkerRedstoneProxyClient;
import dev.ryanhcode.sable.Sable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ProxyNetwork {
    private static final double MAX_INTERACTION_DISTANCE_SQR = 100.0;

    private ProxyNetwork() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(ProxyConfigPayload.TYPE, ProxyConfigPayload.STREAM_CODEC, ProxyNetwork::handleConfig);
        registrar.playToServer(ProxyFaceUpdatePayload.TYPE, ProxyFaceUpdatePayload.STREAM_CODEC, ProxyNetwork::handleFaceUpdate);
    }

    private static void handleConfig(ProxyConfigPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist == Dist.CLIENT) {
                WalkerRedstoneProxyClient.handleConfig(payload);
            }
        });
    }

    private static void handleFaceUpdate(ProxyFaceUpdatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            ServerLevel level = player.serverLevel();
            BlockPos pos = payload.pos();
            if (!level.hasChunkAt(pos)) {
                return;
            }
            if (!(level.getBlockEntity(pos) instanceof WalkerRedstoneProxyBlockEntity proxy)) {
                return;
            }
            if (Sable.HELPER.distanceSquaredWithSubLevels(level, player.position(), Vec3.atCenterOf(pos)) > MAX_INTERACTION_DISTANCE_SQR) {
                return;
            }

            ProxyFace[] faces = ProxyFace.values();
            ProxyAction[] actions = ProxyAction.values();
            if (payload.face() < 0 || payload.face() >= faces.length) {
                return;
            }
            if (payload.action() < 0 || payload.action() >= actions.length) {
                return;
            }

            proxy.setFaceAction(faces[payload.face()], actions[payload.action()]);
            PacketDistributor.sendToPlayer(player, new ProxyConfigPayload(pos, proxy.faceActionsCopy(), false));
        });
    }
}
