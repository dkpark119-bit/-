package com.customfishing.model;

import org.bukkit.Material;

public enum ScrollType {
    SPEED("시간", "잡는 시간 감소 강화서", "&b", Material.PAPER),
    DOUBLE("두배", "물고기 2배 강화서", "&e", Material.PAPER),
    LUCK("행운", "행운 강화서", "&a", Material.PAPER);

    private final String cmdKey;
    private final String displayName;
    private final String color;
    private final Material material;

    ScrollType(String cmdKey, String displayName, String color, Material material) {
        this.cmdKey = cmdKey;
        this.displayName = displayName;
        this.color = color;
        this.material = material;
    }

    public String getCmdKey() { return cmdKey; }
    public String getDisplayName() { return displayName; }
    public String getColor() { return color; }
    public Material getMaterial() { return material; }

    public static ScrollType fromInput(String s) {
        if (s == null) return null;
        for (ScrollType t : values()) {
            if (t.name().equalsIgnoreCase(s) || t.cmdKey.equalsIgnoreCase(s)) return t;
        }
        return null;
    }
}
