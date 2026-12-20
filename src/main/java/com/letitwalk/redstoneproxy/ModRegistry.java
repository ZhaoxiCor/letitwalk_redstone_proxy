package com.letitwalk.redstoneproxy;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRegistry {
    public static final String MOD_ID = "letitawlk_redstone_proxy";

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD_ID);

    public static final DeferredBlock<WalkerRedstoneProxyBlock> WALKER_REDSTONE_PROXY = BLOCKS.register(
            "walker_redstone_proxy",
            () -> new WalkerRedstoneProxyBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.0F, 6.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()));

    public static final DeferredItem<WalkerRedstoneProxyItem> WALKER_REDSTONE_PROXY_ITEM = ITEMS.register(
            "walker_redstone_proxy",
            () -> new WalkerRedstoneProxyItem(WALKER_REDSTONE_PROXY.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WalkerRedstoneProxyBlockEntity>> WALKER_REDSTONE_PROXY_BE =
            BLOCK_ENTITIES.register(
                    "walker_redstone_proxy",
                    () -> BlockEntityType.Builder.of(WalkerRedstoneProxyBlockEntity::new, WALKER_REDSTONE_PROXY.get()).build(null));

    private ModRegistry() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
    }
}
