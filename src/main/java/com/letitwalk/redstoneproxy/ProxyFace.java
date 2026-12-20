package com.letitwalk.redstoneproxy;

import net.minecraft.core.Direction;

/**
 * The six faces of the redstone proxy, relative to the block's horizontal facing.
 * The relative mapping matches the reference Create: Flight Control proxy:
 * front = facing, back = opposite, left = clockwise, right = counter-clockwise,
 * top = up, bottom = down.
 */
public enum ProxyFace {
    FRONT("front"),
    BACK("back"),
    LEFT("left"),
    RIGHT("right"),
    TOP("top"),
    BOTTOM("bottom");

    private final String id;

    ProxyFace(String id) {
        this.id = id;
    }

    public Direction worldDirection(Direction facing) {
        return switch (this) {
            case FRONT -> facing;
            case BACK -> facing.getOpposite();
            case LEFT -> facing.getClockWise();
            case RIGHT -> facing.getCounterClockWise();
            case TOP -> Direction.UP;
            case BOTTOM -> Direction.DOWN;
        };
    }

    public String translationKey() {
        return "letitawlk_redstone_proxy.proxy.face." + id;
    }
}
