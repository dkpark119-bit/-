package com.customfishing.model;

import java.util.EnumMap;
import java.util.Map;

public class RodData {
    private final String id;
    private final RodType type;
    private int maxDurability; // 0 = 무한 내구도
    private double baseSpeedBonus; // 잡는 시간 감소 % (최대 85%)
    private double baseLuckBonus;  // 상위 등급 확률 보정 %
    private double baseDoubleChance; // 물고기 2배 확률 %
    private int maxEnhances; // BASIC 전용
    private final Map<FishGrade, Double> gradeChances = new EnumMap<>(FishGrade.class); // GRADE_ONLY 전용

    public RodData(String id, RodType type) {
        this.id = id;
        this.type = type;
        this.maxDurability = 100;
        this.baseSpeedBonus = 0.0;
        this.baseLuckBonus = 0.0;
        this.baseDoubleChance = 0.0;
        this.maxEnhances = type.isEnhanceable() ? 10 : 0;
        for (FishGrade g : FishGrade.values()) {
            gradeChances.put(g, 0.0);
        }
        if (type == RodType.GRADE_ONLY) {
            gradeChances.put(FishGrade.RARE, 100.0);
        }
    }

    public String getId() { return id; }
    public RodType getType() { return type; }
    public int getMaxDurability() { return maxDurability; }
    public void setMaxDurability(int maxDurability) { this.maxDurability = Math.max(0, maxDurability); }
    public double getBaseSpeedBonus() { return baseSpeedBonus; }
    public void setBaseSpeedBonus(double baseSpeedBonus) { this.baseSpeedBonus = Math.max(0.0, Math.min(85.0, baseSpeedBonus)); }
    public double getBaseLuckBonus() { return baseLuckBonus; }
    public void setBaseLuckBonus(double baseLuckBonus) { this.baseLuckBonus = Math.max(0.0, baseLuckBonus); }
    public double getBaseDoubleChance() { return baseDoubleChance; }
    public void setBaseDoubleChance(double baseDoubleChance) { this.baseDoubleChance = Math.max(0.0, Math.min(100.0, baseDoubleChance)); }
    public int getMaxEnhances() { return maxEnhances; }
    public void setMaxEnhances(int maxEnhances) { this.maxEnhances = type.isEnhanceable() ? Math.max(0, maxEnhances) : 0; }
    public Map<FishGrade, Double> getGradeChances() { return gradeChances; }
}
