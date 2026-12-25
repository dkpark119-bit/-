package com.customfishing.manager;

import com.customfishing.CustomFishingPlugin;
import com.customfishing.model.FishGrade;
import com.customfishing.model.RodData;
import com.customfishing.model.RodType;
import com.customfishing.model.ScrollType;
import com.customfishing.util.ColorUtil;
import com.customfishing.util.PdcKeys;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class RodManager {
    private final CustomFishingPlugin plugin;
    private final File file;
    private final Map<String, RodData> rods = new LinkedHashMap<>();

    public RodManager(CustomFishingPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "rods.yml");
        load();
    }

    public void load() {
        rods.clear();
        if (!file.exists()) return;
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection sec = cfg.getConfigurationSection("rods");
        if (sec == null) return;

        for (String id : sec.getKeys(false)) {
            ConfigurationSection s = sec.getConfigurationSection(id);
            if (s == null) continue;
            RodType type = RodType.valueOf(s.getString("type", "BASIC"));
            RodData data = new RodData(id, type);
            data.setMaxDurability(s.getInt("max-durability", 100));
            data.setBaseSpeedBonus(s.getDouble("base-speed", 0.0));
            data.setBaseLuckBonus(s.getDouble("base-luck", 0.0));
            data.setBaseDoubleChance(s.getDouble("base-double", 0.0));
            data.setMaxEnhances(s.getInt("max-enhances", type.isEnhanceable() ? 10 : 0));

            ConfigurationSection gc = s.getConfigurationSection("grade-chances");
            if (gc != null) {
                for (FishGrade g : FishGrade.values()) {
                    data.getGradeChances().put(g, gc.getDouble(g.name(), 0.0));
                }
            }
            rods.put(id, data);
        }
    }

    public void save() {
        YamlConfiguration cfg = new YamlConfiguration();
        for (RodData data : rods.values()) {
            String path = "rods." + data.getId();
            cfg.set(path + ".type", data.getType().name());
            cfg.set(path + ".max-durability", data.getMaxDurability());
            cfg.set(path + ".base-speed", data.getBaseSpeedBonus());
            cfg.set(path + ".base-luck", data.getBaseLuckBonus());
            cfg.set(path + ".base-double", data.getBaseDoubleChance());
            cfg.set(path + ".max-enhances", data.getMaxEnhances());
            for (Map.Entry<FishGrade, Double> e : data.getGradeChances().entrySet()) {
                cfg.set(path + ".grade-chances." + e.getKey().name(), e.getValue());
            }
        }
        try {
            cfg.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("rods.yml 저장 실패: " + e.getMessage());
        }
    }

    public RodData createRod(String id, RodType type) {
        RodData data = new RodData(id, type);
        rods.put(id, data);
        save();
        return data;
    }

    public RodData getRod(String id) { return rods.get(id); }

    public boolean deleteRod(String id) {
        if (rods.remove(id) != null) {
            save();
            return true;
        }
        return false;
    }

    public Collection<RodData> getAllRods() { return rods.values(); }

    public ItemStack createRodItem(RodData data) {
        ItemStack rod = new ItemStack(Material.FISHING_ROD);
        ItemMeta meta = rod.getItemMeta();
        if (meta != null) {
            PdcKeys keys = plugin.getPdcKeys();
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(keys.rodId, PersistentDataType.STRING, data.getId());
            pdc.set(keys.rodCurDurability, PersistentDataType.INTEGER, data.getMaxDurability());
            pdc.set(keys.rodEnhanceCount, PersistentDataType.INTEGER, 0);
            pdc.set(keys.rodBonusSpeed, PersistentDataType.DOUBLE, 0.0);
            pdc.set(keys.rodBonusDouble, PersistentDataType.DOUBLE, 0.0);
            pdc.set(keys.rodBonusLuck, PersistentDataType.DOUBLE, 0.0);

            if (data.getMaxDurability() == 0) {
                meta.setUnbreakable(true);
            }
            meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);
            rod.setItemMeta(meta);
        }
        updateRodVisuals(rod, data);
        return rod;
    }

    public void updateRodVisuals(ItemStack rod, RodData data) {
        ItemMeta meta = rod.getItemMeta();
        if (meta == null) return;
        PdcKeys keys = plugin.getPdcKeys();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();

        int curDur = pdc.getOrDefault(keys.rodCurDurability, PersistentDataType.INTEGER, data.getMaxDurability());
        int enhanceCount = pdc.getOrDefault(keys.rodEnhanceCount, PersistentDataType.INTEGER, 0);
        double bonusSpeed = pdc.getOrDefault(keys.rodBonusSpeed, PersistentDataType.DOUBLE, 0.0);
        double bonusDouble = pdc.getOrDefault(keys.rodBonusDouble, PersistentDataType.DOUBLE, 0.0);
        double bonusLuck = pdc.getOrDefault(keys.rodBonusLuck, PersistentDataType.DOUBLE, 0.0);

        double totalSpeed = Math.min(85.0, data.getBaseSpeedBonus() + bonusSpeed);
        double totalDouble = Math.min(100.0, data.getBaseDoubleChance() + bonusDouble);
        double totalLuck = data.getBaseLuckBonus() + bonusLuck;

        String titlePrefix = data.getType() == RodType.BASIC ? "&b" : "&d";
        String enhanceSuffix = (data.getType().isEnhanceable() && enhanceCount > 0) ? " &e(+" + enhanceCount + ")" : "";
        meta.displayName(ColorUtil.text(titlePrefix + "&l" + data.getId() + enhanceSuffix));

        List<String> lore = new ArrayList<>();
        lore.add("&7종류: &f" + data.getType().getDisplayName() + (data.getType().isEnhanceable() ? "" : " &c[강화 불가]"));
        if (data.getMaxDurability() <= 0) {
            lore.add("&7내구도: &a무한");
        } else {
            lore.add("&7내구도: &f" + curDur + " / " + data.getMaxDurability());
        }
        lore.add("");
        lore.add("&b▪ 잡는 시간 감소: &f" + String.format("%.1f%%", totalSpeed));
        lore.add("&e▪ 물고기 2배 확률: &f" + String.format("%.1f%%", totalDouble));
        lore.add("&a▪ 행운(상위등급 보정): &f+" + String.format("%.1f%%", totalLuck));

        if (data.getType().isEnhanceable()) {
            lore.add("");
            lore.add("&6▪ 강화 횟수: &f" + enhanceCount + " / " + data.getMaxEnhances());
            lore.add("&8(인벤토리에서 강화서를 커서로 집어 클릭)");
        } else {
            lore.add("");
            lore.add("&d▪ 전용 출현 등급:");
            for (FishGrade g : FishGrade.values()) {
                double c = data.getGradeChances().getOrDefault(g, 0.0);
                if (c > 0) {
                    lore.add("  " + g.getColoredName() + "&7: &f" + String.format("%.1f%%", c));
                }
            }
        }
        meta.lore(ColorUtil.lore(lore));

        // 바닐라 내구도 바 동기화
        if (meta instanceof Damageable dmg) {
            if (data.getMaxDurability() <= 0) {
                meta.setUnbreakable(true);
                dmg.setDamage(0);
            } else {
                meta.setUnbreakable(false);
                int maxVanilla = Material.FISHING_ROD.getMaxDurability();
                double usedRatio = 1.0 - ((double) curDur / data.getMaxDurability());
                int visualDamage = (int) Math.round(usedRatio * maxVanilla);
                dmg.setDamage(Math.max(0, Math.min(maxVanilla - 1, visualDamage)));
            }
        }

        rod.setItemMeta(meta);
    }

    public RodData getRodDataFromItem(ItemStack item) {
        if (item == null || item.getType() != Material.FISHING_ROD || !item.hasItemMeta()) return null;
        String id = item.getItemMeta().getPersistentDataContainer().get(plugin.getPdcKeys().rodId, PersistentDataType.STRING);
        return id != null ? rods.get(id) : null;
    }

    public ItemStack createEnhanceScroll(ScrollType type, double success, double fail, double destroy, double amount, int count) {
        ItemStack item = new ItemStack(type.getMaterial(), Math.max(1, count));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.text(type.getColor() + "&l[" + type.getDisplayName() + "]"));
            meta.lore(ColorUtil.lore(Arrays.asList(
                    "&7효과: " + type.getColor() + "+" + String.format("%.1f%%", amount),
                    "",
                    "&a▪ 성공 확률: &f" + String.format("%.1f%%", success),
                    "&7▪ 실패 확률: &f" + String.format("%.1f%%", fail),
                    "&c▪ 파괴 확률: &f" + String.format("%.1f%%", destroy),
                    "",
                    "&e인벤토리에서 이 강화서를 집어",
                    "&e기본 낚시대를 클릭하면 강화됩니다."
            )));
            PdcKeys keys = plugin.getPdcKeys();
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            pdc.set(keys.scrollType, PersistentDataType.STRING, type.name());
            pdc.set(keys.scrollSuccess, PersistentDataType.DOUBLE, success);
            pdc.set(keys.scrollFail, PersistentDataType.DOUBLE, fail);
            pdc.set(keys.scrollDestroy, PersistentDataType.DOUBLE, destroy);
            pdc.set(keys.scrollAmount, PersistentDataType.DOUBLE, amount);
            item.setItemMeta(meta);
        }
        return item;
    }

    public boolean isEnhanceScroll(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(plugin.getPdcKeys().scrollType, PersistentDataType.STRING);
    }
}
