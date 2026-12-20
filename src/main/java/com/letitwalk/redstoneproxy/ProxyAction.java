package com.letitwalk.redstoneproxy;

import java.util.Locale;

/**
 * Walker actions that a proxy face can drive. Cycling order is the enum order.
 */
public enum ProxyAction {
    FORWARD,
    BACK,
    LEFT,
    RIGHT,
    SUSPENSION_UP,
    SUSPENSION_DOWN,
    CRAB,
    JUMP,
    NONE,
    GALLOP,
    FLIGHT,
    DASH,
    GRAB,
    GEAR;

    public ProxyAction next() {
        ProxyAction[] values = values();
        return values[(ordinal() + 1) % values.length];
    }

    public String translationKey() {
        return "letitawlk_redstone_proxy.proxy.action." + name().toLowerCase(Locale.ROOT);
    }
}
