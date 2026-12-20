package com.letitwalk.redstoneproxy;

import com.letitwalk.redstoneproxy.network.ProxyNetwork;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Companion mod for Let it Walk!:
 * - Simplified Chinese translations for let_it_walk, dashpanels and letitwalk_remote.
 * - Walker Redstone Proxy block/item that drives a linked walker from per-face redstone signals.
 */
@Mod(ModRegistry.MOD_ID)
public final class RedstoneProxyMod {
    public RedstoneProxyMod(IEventBus modBus, ModContainer modContainer) {
        ModRegistry.register(modBus);
        modBus.addListener(RedstoneProxyMod::addCreative);
        modBus.addListener(ProxyNetwork::register);
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
            event.accept(ModRegistry.WALKER_REDSTONE_PROXY_ITEM.get());
        }
    }
}
