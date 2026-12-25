package com.customfishing.manager;

import com.customfishing.CustomFishingPlugin;
import com.customfishing.model.FishingZone;
import com.customfishing.util.ColorUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class ZoneManager {
    private final CustomFishingPlugin plugin;
    private final File file;
    private final Map<String, FishingZone> zones = new LinkedHashMap<>();

    // 관리자별 Pos1 / Pos2 선택 좌표
    private final Map<UUID, Location> pos1Map = new HashMap<>();
    private final Map<UUID, Location> pos2Map = new HashMap<>();

    public ZoneManager(CustomFishingPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "zones.yml");
        load();
    }

    public void load() {
        zones.clear();
        if (!file.exists()) return;
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection sec = cfg.getConfigurationSection("zones");
        if (sec == null) return;

        for (String name : sec.getKeys(false)) {
            ConfigurationSection s = sec.getConfigurationSection(name);
            if (s == null) continue;
            FishingZone zone = new FishingZone(
                    name,
                    s.getString("world", "world"),
                    s.getInt("minX"),
                    s.getInt("minZ"),
                    s.getInt("maxX"),
                    s.getInt("maxZ")
            );
            zone.getAllowedFish().addAll(s.getStringList("allowed-fish"));
            zones.put(name, zone);
        }
    }

    public void save() {
        YamlConfiguration cfg = new YamlConfiguration();
        for (FishingZone z : zones.values()) {
            String path = "zones." + z.getName();
            cfg.set(path + ".world", z.getWorldName());
            cfg.set(path + ".minX", z.getMinX());
            cfg.set(path + ".maxX", z.getMaxX());
            cfg.set(path + ".minZ", z.getMinZ());
            cfg.set(path + ".maxZ", z.getMaxZ());
            cfg.set(path + ".allowed-fish", new ArrayList<>(z.getAllowedFish()));
        }
        try {
            cfg.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("zones.yml 저장 실패: " + e.getMessage());
        }
    }

    public ItemStack createZoneTool() {
        ItemStack shovel = new ItemStack(Material.WOODEN_SHOVEL);
        ItemMeta meta = shovel.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.text("&e&l[낚시 지역 지정 도구]"));
            meta.lore(ColorUtil.lore(Arrays.asList(
                    "&a[좌클릭] &f지점 1 (X1, Z1) 설정",
                    "&b[우클릭] &f지점 2 (X2, Z2) 설정",
                    "&7지정 후 &e/낚시 지역 생성 <이름>"
            )));
            meta.getPersistentDataContainer().set(plugin.getPdcKeys().zoneTool, PersistentDataType.BYTE, (byte) 1);
            shovel.setItemMeta(meta);
        }
        return shovel;
    }

    public boolean isZoneTool(ItemStack item) {
        if (item == null || item.getType() != Material.WOODEN_SHOVEL || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(plugin.getPdcKeys().zoneTool, PersistentDataType.BYTE);
    }

    public void setPos1(UUID uuid, Location loc) { pos1Map.put(uuid, loc); }
    public void setPos2(UUID uuid, Location loc) { pos2Map.put(uuid, loc); }
    public Location getPos1(UUID uuid) { return pos1Map.get(uuid); }
    public Location getPos2(UUID uuid) { return pos2Map.get(uuid); }

    public FishingZone createZone(String name, Location p1, Location p2) {
        FishingZone zone = new FishingZone(name, p1.getWorld().getName(), p1.getBlockX(), p1.getBlockZ(), p2.getBlockX(), p2.getBlockZ());
        zones.put(name, zone);
        save();
        return zone;
    }

    public boolean deleteZone(String name) {
        if (zones.remove(name) != null) {
            save();
            return true;
        }
        return false;
    }

    public FishingZone getZone(String name) { return zones.get(name); }
    public Collection<FishingZone> getAllZones() { return zones.values(); }

    public FishingZone getZoneAt(Location loc) {
        for (FishingZone z : zones.values()) {
            if (z.contains(loc)) return z;
        }
        return null;
    }
}
