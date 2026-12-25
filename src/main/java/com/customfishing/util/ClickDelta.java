package com.customfishing.util;

import org.bukkit.event.inventory.ClickType;

public final class ClickDelta {
    private ClickDelta() {}

    public static double getDelta(ClickType type, double small, double large) {
        if (type == ClickType.LEFT) return small;
        if (type == ClickType.SHIFT_LEFT) return large;
        if (type == ClickType.RIGHT) return -small;
        if (type == ClickType.SHIFT_RIGHT) return -large;
        return 0.0;
    }

    public static int getIntDelta(ClickType type, int small, int large) {
        if (type == ClickType.LEFT) return small;
        if (type == ClickType.SHIFT_LEFT) return large;
        if (type == ClickType.RIGHT) return -small;
        if (type == ClickType.SHIFT_RIGHT) return -large;
        return 0;
    }
}
