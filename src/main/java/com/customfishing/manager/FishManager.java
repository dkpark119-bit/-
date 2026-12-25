package com.customfishing.manager;

import com.customfishing.CustomFishingPlugin;
import com.customfishing.model.FishData;
import com.customfishing.model.FishGrade;
import com.customfishing.util.ColorUtil;
import com.customfishing.util.PdcKeys;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class FishManager {
    private final CustomFishingPlugin plugin;
    private final File file;
    private final Map<String, FishData> fishMap = new LinkedHashMap<>();

    public FishManager(CustomFishingPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "fish.yml");
        load();
    }

    public void load() {
        fishMap.clear();
        if (!file.exists()) {
            // 기본 샘플 물고기 3종 자동 생성
            FishData f1 = new FishData("고등어");
            f1.setGrade(FishGrade.COMMON);
            f1.setMinLength(15); f1.setMaxLength(45);
            f1.setMinPrice(100); f1.setMaxPrice(350);
            f1.setIcon(new ItemStack(Material.COD));
            fishMap.put(f1.getId(), f1);

            FishData f2 = new FishData("연어");
            f2.setGrade(FishGrade.UNCOMMON);
            f2.setMinLength(30); f2.setMaxLength(80);
            f2.setMinPrice(300); f2.setMaxPrice(900);
            f2.setIcon(new ItemStack(Material.SALMON));
            fishMap.put(f2.getId(), f2);

            FishData f3 = new FishData("황금잉어");
            f3.setGrade(FishGrade.LEGENDARY);
            f3.setMinLength(60); f3.setMaxLength(150);
            f3.setMinPrice(3000); f3.setMaxPrice(12000);
            f3.setIcon(new ItemStack(Material.TROPICAL_FISH));
            fishMap.put(f3.getId(), f3);

            save();
            return;
        }

        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection sec = cfg.getConfigurationSection("fish");
        if (sec == null) return;

        for (String id : sec.getKeys(false)) {
            ConfigurationSection s = sec.getConfigurationSection(id);
            if (s == null) continue;
            FishData data = new FishData(id);
            data.setGrade(FishGrade.fromName(s.getString("grade", "COMMON")));
            data.setMinLength(s.getDouble("min-length", 10.0));
            data.setMaxLength(s.getDouble("max-length", 50.0));
            data.setMinPrice(s.getDouble("min-price", 100.0));
            data.setMaxPrice(s.getDouble("max-price", 500.0));
            ItemStack icon = s.getItemStack("icon");
            if (icon != null) data.setIcon(icon);
            fishMap.put(id, data);
        }
    }

    public void save() {
        YamlConfiguration cfg = new YamlConfiguration();
        for (FishData data : fishMap.values()) {
            String path = "fish." + data.getId();
            cfg.set(path + ".grade", data.getGrade().name());
            cfg.set(path + ".min-length", data.getMinLength());
            cfg.set(path + ".max-length", data.getMaxLength());
            cfg.set(path + ".min-price", data.getMinPrice());
            cfg.set(path + ".max-price", data.getMaxPrice());
            cfg.set(path + ".icon", data.getIcon());
        }
        try {
            cfg.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("fish.yml 저장 실패: " + e.getMessage());
        }
    }

    public FishData getOrCreateFish(String id) {
        return fishMap.computeIfAbsent(id, k -> {
            FishData data = new FishData(k);
            save();
            return data;
        });
    }

    public FishData getFish(String id) {
        return fishMap.get(id);
    }

    public void deleteFish(String id) {
        fishMap.remove(id);
        save();
    }

    public Collection<FishData> getAllFish() {
        return fishMap.values();
    }

    public List<FishData> getFishByGrade(FishGrade grade, Set<String> zoneFilter) {
        List<FishData> result = new ArrayList<>();
        for (FishData data : fishMap.values()) {
            if (data.getGrade() != grade) continue;
            if (zoneFilter != null && !zoneFilter.isEmpty() && !zoneFilter.contains(data.getId())) continue;
            result.add(data);
        }
        return result;
    }

    public ItemStack createCaughtFishItem(FishData data, double length, String catcherName) {
        double roundedLen = Math.round(length * 10.0) / 10.0;
        double price = data.calculatePrice(roundedLen);

        ItemStack item = data.getIcon();
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.text(data.getGrade().getColorCode() + "[" + data.getGrade().getDisplayName() + "] &f" + data.getId()));
            List<String> lore = Arrays.asList(
                    "&7등급: " + data.getGrade().getColoredName(),
                    "&7길이: &e" + String.format("%.1f", roundedLen) + "cm",
                    "&7판매가: &a" + String.format("%,.0f", price) + "원",
                    "&8낚은 사람: " + catcherName
            );
            meta.lore(ColorUtil.lore(lore));

            PdcKeys keys = plugin.getPdcKeys();
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(keys.fishId, PersistentDataType.STRING, data.getId());
            pdc.set(keys.fishGrade, PersistentDataType.STRING, data.getGrade().name());
            pdc.set(keys.fishLength, PersistentDataType.DOUBLE, roundedLen);
            pdc.set(keys.fishPrice, PersistentDataType.DOUBLE, price);
            item.setItemMeta(meta);
        }
        return item;
    }

    public boolean isCaughtFish(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(plugin.getPdcKeys().fishId, PersistentDataType.STRING);
    }

    public double getFishPrice(ItemStack item) {
        if (!isCaughtFish(item)) return 0.0;
        Double p = item.getItemMeta().getPersistentDataContainer().get(plugin.getPdcKeys().fishPrice, PersistentDataType.DOUBLE);
        return p != null ? p : 0.0;
    }
}
