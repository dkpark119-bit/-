package com.customfishing.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public class GuiHolder implements InventoryHolder {
    private final GuiType type;
    private final String targetId;
    private final int page;
    private Inventory inventory;

    public GuiHolder(GuiType type, String targetId, int page) {
        this.type = type;
        this.targetId = targetId;
        this.page = page;
    }

    public GuiHolder(GuiType type, String targetId) {
        this(type, targetId, 0);
    }

    public GuiHolder(GuiType type) {
        this(type, "", 0);
    }

    public void setInventory(Inventory inventory) { this.inventory = inventory; }
    @Override public @NotNull Inventory getInventory() { return inventory; }
    public GuiType getType() { return type; }
    public String getTargetId() { return targetId; }
    public int getPage() { return page; }
}
