package com.customfishing.model;

public enum RodType {
    BASIC("기본 낚시대", true),
    GRADE_ONLY("특정 등급 낚시대", false);

    private final String displayName;
    private final boolean enhanceable;

    RodType(String displayName, boolean enhanceable) {
        this.displayName = displayName;
        this.enhanceable = enhanceable;
    }

    public String getDisplayName() { return displayName; }
    public boolean isEnhanceable() { return enhanceable; }

    public static RodType fromInput(String input) {
        if (input == null) return null;
        if (input.equalsIgnoreCase("기본") || input.equalsIgnoreCase("basic")) return BASIC;
        if (input.equalsIgnoreCase("등급") || input.equalsIgnoreCase("특정등급") || input.equalsIgnoreCase("grade")) return GRADE_ONLY;
        return null;
    }
}
