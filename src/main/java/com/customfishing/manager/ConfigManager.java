package com.customfishing.manager;

import com.customfishing.CustomFishingPlugin;
import com.customfishing.model.FishGrade;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class ConfigManager {
    private final CustomFishingPlugin plugin;
    private final File file;
    private final Map<FishGrade, Double> globalGradeChances = new EnumMap<>(FishGrade.class);
    private final List<ItemStack> treasureItems = new ArrayList<>();

    public ConfigManager(CustomFishingPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "settings.yml");
        load();
    }

    public void load() {
        globalGradeChances.clear();
        treasureItems.clear();

        if (!file.exists()) {
            for (FishGrade g : FishGrade.values()) {
                globalGradeChances.put(g, g.getDefaultChance());
            }
            save();
            return;
        }

        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        for (FishGrade g : FishGrade.values()) {
            globalGradeChances.put(g, cfg.getDouble("grade-chances." + g.name(), g.getDefaultChance()));
        }

        List<?> rawList = cfg.getList("treasure-items");
        if (rawList != null) {
            for (Object obj : rawList) {
                if (obj instanceof ItemStack item && !item.getType().isAir()) {
                    treasureItems.add(item);
                }
            }
        }
    }

    public void save() {
        YamlConfiguration cfg = new YamlConfiguration();
        for (Map.Entry<FishGrade, Double> entry : globalGradeChances.entrySet()) {
            cfg.set("grade-chances." + entry.getKey().name(), entry.getValue());
        }
        cfg.set("treasure-items", treasureItems);
        try {
            cfg.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("settings.yml 저장 실패: " + e.getMessage());
        }
    }

    public double getGradeChance(FishGrade grade) {
        return globalGradeChances.getOrDefault(grade, 0.0);
    }

    public void setGradeChance(FishGrade grade, double value) {
        globalGradeChances.put(grade, Math.max(0.0, Math.round(value * 10.0) / 10.0));
        save();
    }

    public Map<FishGrade, Double> getGlobalGradeChances() {
        return globalGradeChances;
    }

    public List<ItemStack> getTreasureItems() {
        return treasureItems;
    }

    public void setTreasureItems(List<ItemStack> items) {
        treasureItems.clear();
        for (ItemStack item : items) {
            if (item != null && !item.getType().isAir()) {
                treasureItems.add(item.clone());
            }
        }
        save();
    }

    public ItemStack pickRandomTreasure(Random random) {
        if (treasureItems.isEmpty()) return null;
        return treasureItems.get(random.nextInt(treasureItems.size())).clone();
    }
}
