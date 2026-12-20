package com.letitwalk.redstoneproxy;

import dev.letitwalk.content.WalkerLink;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.UUID;

public class WalkerRedstoneProxyItem extends BlockItem implements WalkerLink.Linkable {
    public WalkerRedstoneProxyItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void link(ItemStack stack, UUID walkerId) {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("linkedWalker", walkerId);
        BlockItem.setBlockEntityData(stack, ModRegistry.WALKER_REDSTONE_PROXY_BE.get(), tag);
    }

    @Override
    public UUID linked(ItemStack stack) {
        CustomData data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data == null) {
            return null;
        }
        return WalkerLink.read(data.copyTag());
    }

    @Override
    public Component linkedMessage() {
        return Component.translatable("letitwalk_redstone_proxy.link.proxy");
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        WalkerLink.tooltip(linked(stack), tooltip);
        tooltip.add(Component.translatable("tooltip.letitwalk_redstone_proxy.walker_redstone_proxy.summary").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.letitwalk_redstone_proxy.walker_redstone_proxy.bind").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.letitwalk_redstone_proxy.walker_redstone_proxy.bind_item").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.letitwalk_redstone_proxy.walker_redstone_proxy.configure").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.letitwalk_redstone_proxy.walker_redstone_proxy.defaults").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.letitwalk_redstone_proxy.walker_redstone_proxy.analog").withStyle(ChatFormatting.DARK_GRAY));
    }
}
