package com.customfishing.model;

import org.bukkit.Location;

import java.util.HashSet;
import java.util.Set;

public class FishingZone {
    private final String name;
    private String worldName;
    private int minX;
    private int maxX;
    private int minZ;
    private int maxZ;
    private final Set<String> allowedFish = new HashSet<>();

    public FishingZone(String name, String worldName, int x1, int z1, int x2, int z2) {
        this.name = name;
        this.worldName = worldName;
        this.minX = Math.min(x1, x2);
        this.maxX = Math.max(x1, x2);
        this.minZ = Math.min(z1, z2);
        this.maxZ = Math.max(z1, z2);
    }

    public boolean contains(Location loc) {
        if (loc == null || loc.getWorld() == null) return false;
        if (!loc.getWorld().getName().equals(worldName)) return false;
        int x = loc.getBlockX();
        int z = loc.getBlockZ();
        return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
    }

    public String getName() { return name; }
    public String getWorldName() { return worldName; }
    public int getMinX() { return minX; }
    public int getMaxX() { return maxX; }
    public int getMinZ() { return minZ; }
    public int getMaxZ() { return maxZ; }
    public Set<String> getAllowedFish() { return allowedFish; }
}
