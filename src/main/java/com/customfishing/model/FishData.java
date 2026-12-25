package com.customfishing.model;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class FishData {
    private final String id;
    private FishGrade grade;
    private double minLength;
    private double maxLength;
    private double minPrice;
    private double maxPrice;
    private ItemStack icon;

    public FishData(String id) {
        this.id = id;
        this.grade = FishGrade.COMMON;
        this.minLength = 10.0;
        this.maxLength = 50.0;
        this.minPrice = 100.0;
        this.maxPrice = 500.0;
        this.icon = new ItemStack(Material.COD);
    }

    public String getId() { return id; }
    public FishGrade getGrade() { return grade; }
    public void setGrade(FishGrade grade) { this.grade = grade; }
    public double getMinLength() { return minLength; }
    public void setMinLength(double minLength) { this.minLength = Math.max(1.0, minLength); }
    public double getMaxLength() { return maxLength; }
    public void setMaxLength(double maxLength) { this.maxLength = Math.max(this.minLength, maxLength); }
    public double getMinPrice() { return minPrice; }
    public void setMinPrice(double minPrice) { this.minPrice = Math.max(0.0, minPrice); }
    public double getMaxPrice() { return maxPrice; }
    public void setMaxPrice(double maxPrice) { this.maxPrice = Math.max(this.minPrice, maxPrice); }

    public ItemStack getIcon() {
        return icon != null ? icon.clone() : new ItemStack(Material.COD);
    }

    public void setIcon(ItemStack icon) {
        if (icon != null && !icon.getType().isAir()) {
            ItemStack copy = icon.clone();
            copy.setAmount(1);
            this.icon = copy;
        }
    }

    public double calculatePrice(double length) {
        if (maxLength <= minLength) return minPrice;
        double ratio = (length - minLength) / (maxLength - minLength);
        ratio = Math.max(0.0, Math.min(1.0, ratio));
        return Math.round((minPrice + ratio * (maxPrice - minPrice)) * 10.0) / 10.0;
    }
}
