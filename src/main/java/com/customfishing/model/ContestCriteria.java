package com.customfishing.model;

public enum ContestCriteria {
    MAX_LENGTH("최대 길이 (가장 긴 물고기)"),
    HIGHEST_GRADE("최고 등급 (가장 높은 등급)"),
    GRADE_SCORE_SUM("등급 점수 합산 (누적 점수)");

    private final String displayName;

    ContestCriteria(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }

    public ContestCriteria next() {
        ContestCriteria[] vals = values();
        return vals[(this.ordinal() + 1) % vals.length];
    }
}
