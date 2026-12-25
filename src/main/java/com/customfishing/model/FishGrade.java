package com.customfishing.model;

import org.bukkit.Material;

public enum FishGrade {
    COMMON("하급", "&7", 1, 45.0, Material.LIGHT_GRAY_DYE),
    UNCOMMON("중급", "&a", 2, 25.0, Material.LIME_DYE),
    RARE("상급", "&b", 3, 15.0, Material.LIGHT_BLUE_DYE),
    EPIC("최상급", "&5", 4, 8.0, Material.PURPLE_DYE),
    LEGENDARY("전설", "&6", 5, 4.0, Material.ORANGE_DYE),
    MYTHIC("신화", "&d", 6, 1.5, Material.MAGENTA_DYE),
    TREASURE("보물", "&e", 7, 1.5, Material.CHEST);

    private final String displayName;
    private final String colorCode;
    private final int tierScore;
    private final double defaultChance;
    private final Material icon;

    FishGrade(String displayName, String colorCode, int tierScore, double defaultChance, Material icon) {
        this.displayName = displayName;
        this.colorCode = colorCode;
        this.tierScore = tierScore;
        this.defaultChance = defaultChance;
        this.icon = icon;
    }

    public String getDisplayName() { return displayName; }
    public String getColorCode() { return colorCode; }
    public String getColoredName() { return colorCode + displayName; }
    public int getTierScore() { return tierScore; }
    public double getDefaultChance() { return defaultChance; }
    public Material getIcon() { return icon; }

    public FishGrade nextFishableGrade() {
        FishGrade[] fishable = {COMMON, UNCOMMON, RARE, EPIC, LEGENDARY, MYTHIC};
        for (int i = 0; i < fishable.length; i++) {
            if (fishable[i] == this) {
                return fishable[(i + 1) % fishable.length];
            }
        }
        return COMMON;
    }

    public static FishGrade fromName(String s) {
        for (FishGrade g : values()) {
            if (g.name().equalsIgnoreCase(s) || g.displayName.equalsIgnoreCase(s)) {
                return g;
            }
        }
        return COMMON;
    }
}
