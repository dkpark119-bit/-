package com.customfishing.manager;

import com.customfishing.CustomFishingPlugin;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CodexManager {
    public static class FishRecord {
        public double maxLength;
        public int count;

        public FishRecord(double maxLength, int count) {
            this.maxLength = maxLength;
            this.count = count;
        }
    }

    private final CustomFishingPlugin plugin;
    private final File file;
    private final Map<UUID, Map<String, FishRecord>> records = new HashMap<>();

    public CodexManager(CustomFishingPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "codex.yml");
        load();
    }

    public void load() {
        records.clear();
        if (!file.exists()) return;
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection players = cfg.getConfigurationSection("players");
        if (players == null) return;

        for (String uuidStr : players.getKeys(false)) {
            UUID uuid;
            try {
                uuid = UUID.fromString(uuidStr);
            } catch (IllegalArgumentException e) {
                continue;
            }
            ConfigurationSection pSec = players.getConfigurationSection(uuidStr);
            if (pSec == null) continue;
            Map<String, FishRecord> map = new HashMap<>();
            for (String fishId : pSec.getKeys(false)) {
                double maxLen = pSec.getDouble(fishId + ".max-length", 0.0);
                int cnt = pSec.getInt(fishId + ".count", 0);
                map.put(fishId, new FishRecord(maxLen, cnt));
            }
            records.put(uuid, map);
        }
    }

    public void save() {
        YamlConfiguration cfg = new YamlConfiguration();
        for (Map.Entry<UUID, Map<String, FishRecord>> entry : records.entrySet()) {
            String base = "players." + entry.getKey();
            for (Map.Entry<String, FishRecord> f : entry.getValue().entrySet()) {
                cfg.set(base + "." + f.getKey() + ".max-length", f.getValue().maxLength);
                cfg.set(base + "." + f.getKey() + ".count", f.getValue().count);
            }
        }
        try {
            cfg.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("codex.yml 저장 실패: " + e.getMessage());
        }
    }

    public boolean recordCatch(UUID uuid, String fishId, double length) {
        Map<String, FishRecord> map = records.computeIfAbsent(uuid, k -> new HashMap<>());
        FishRecord rec = map.get(fishId);
        boolean isNew = false;
        if (rec == null) {
            map.put(fishId, new FishRecord(length, 1));
            isNew = true;
        } else {
            rec.count++;
            if (length > rec.maxLength) {
                rec.maxLength = length;
            }
        }
        save();
        return isNew;
    }

    public FishRecord getRecord(UUID uuid, String fishId) {
        Map<String, FishRecord> map = records.get(uuid);
        return map != null ? map.get(fishId) : null;
    }

    public int getUnlockedCount(UUID uuid) {
        Map<String, FishRecord> map = records.get(uuid);
        return map != null ? map.size() : 0;
    }
}
