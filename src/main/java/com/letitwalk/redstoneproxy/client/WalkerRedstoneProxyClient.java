package com.letitwalk.redstoneproxy.client;

import com.letitwalk.redstoneproxy.network.ProxyConfigPayload;
import net.minecraft.client.Minecraft;

public final class WalkerRedstoneProxyClient {
    private WalkerRedstoneProxyClient() {
    }

    public static void handleConfig(ProxyConfigPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        if (payload.openScreen()) {
            minecraft.setScreen(new WalkerRedstoneProxyScreen(payload.pos(), payload.faceActions()));
            return;
        }
        if (minecraft.screen instanceof WalkerRedstoneProxyScreen screen && screen.matches(payload.pos())) {
            screen.applyActions(payload.faceActions());
        }
    }
}
