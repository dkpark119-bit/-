package com.customfishing.manager;

import com.customfishing.CustomFishingPlugin;
import com.customfishing.model.ContestCriteria;
import com.customfishing.model.FishGrade;
import com.customfishing.util.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class ContestManager {
    private final CustomFishingPlugin plugin;
    private final File file;

    private int durationMinutes = 30;
    private ContestCriteria criteria = ContestCriteria.MAX_LENGTH;
    private final Map<String, List<ItemStack>> rewards = new HashMap<>(); // "1", "2", "3", "participation"
    private final Map<UUID, List<ItemStack>> pendingRewards = new HashMap<>();

    // 진행 중 대회 상태
    private boolean active = false;
    private long endTimeMillis = 0L;
    private final Map<UUID, Double> scores = new HashMap<>();
    private BukkitTask timerTask;

    public ContestManager(CustomFishingPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "contest.yml");
        rewards.put("1", new ArrayList<>());
        rewards.put("2", new ArrayList<>());
        rewards.put("3", new ArrayList<>());
        rewards.put("participation", new ArrayList<>());
        load();
    }

    public void load() {
        if (!file.exists()) {
            save();
            return;
        }
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        durationMinutes = Math.max(1, cfg.getInt("duration-minutes", 30));
        try {
            criteria = ContestCriteria.valueOf(cfg.getString("criteria", "MAX_LENGTH"));
        } catch (IllegalArgumentException e) {
            criteria = ContestCriteria.MAX_LENGTH;
        }

        for (String key : Arrays.asList("1", "2", "3", "participation")) {
            List<ItemStack> list = new ArrayList<>();
            List<?> raw = cfg.getList("rewards." + key);
            if (raw != null) {
                for (Object o : raw) {
                    if (o instanceof ItemStack is && !is.getType().isAir()) list.add(is);
                }
            }
            rewards.put(key, list);
        }

        pendingRewards.clear();
        ConfigurationSection pSec = cfg.getConfigurationSection("pending-rewards");
        if (pSec != null) {
            for (String uuidStr : pSec.getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(uuidStr);
                    List<?> raw = pSec.getList(uuidStr);
                    List<ItemStack> items = new ArrayList<>();
                    if (raw != null) {
                        for (Object o : raw) {
                            if (o instanceof ItemStack is && !is.getType().isAir()) items.add(is);
                        }
                    }
                    if (!items.isEmpty()) pendingRewards.put(uuid, items);
                } catch (IllegalArgumentException ignored) {}
            }
        }
    }

    public void save() {
        YamlConfiguration cfg = new YamlConfiguration();
        cfg.set("duration-minutes", durationMinutes);
        cfg.set("criteria", criteria.name());
        for (Map.Entry<String, List<ItemStack>> e : rewards.entrySet()) {
            cfg.set("rewards." + e.getKey(), e.getValue());
        }
        for (Map.Entry<UUID, List<ItemStack>> e : pendingRewards.entrySet()) {
            cfg.set("pending-rewards." + e.getKey(), e.getValue());
        }
        try {
            cfg.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("contest.yml 저장 실패: " + e.getMessage());
        }
    }

    public boolean startContest() {
        if (active) return false;
        active = true;
        scores.clear();
        endTimeMillis = System.currentTimeMillis() + (durationMinutes * 60L * 1000L);

        Bukkit.broadcast(ColorUtil.text("&6&l[낚시대회] &f낚시대회가 시작되었습니다!"));
        Bukkit.broadcast(ColorUtil.text("&e▪ 진행 시간: &f" + durationMinutes + "분 &7| &e순위 기준: &f" + criteria.getDisplayName()));

        timerTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!active) return;
            long remaining = endTimeMillis - System.currentTimeMillis();
            if (remaining <= 0) {
                endContest();
            }
        }, 20L, 20L);
        return true;
    }

    public boolean endContest() {
        if (!active) return false;
        active = false;
        if (timerTask != null) {
            timerTask.cancel();
            timerTask = null;
        }

        List<Map.Entry<UUID, Double>> ranking = getSortedRanking();
        Bukkit.broadcast(ColorUtil.text("&6&l================ [ 낚시대회 종료 ] ================"));
        if (ranking.isEmpty()) {
            Bukkit.broadcast(ColorUtil.text("&7참여자가 없어 대회가 종료되었습니다."));
        } else {
            for (int i = 0; i < Math.min(3, ranking.size()); i++) {
                Map.Entry<UUID, Double> e = ranking.get(i);
                OfflinePlayer op = Bukkit.getOfflinePlayer(e.getKey());
                String name = op.getName() != null ? op.getName() : "알수없음";
                Bukkit.broadcast(ColorUtil.text("&e" + (i + 1) + "위 &f" + name + " &7- &b" + formatScore(e.getValue())));
            }
            // 보상 지급
            for (int i = 0; i < ranking.size(); i++) {
                UUID uuid = ranking.get(i).getKey();
                if (i == 0) grantReward(uuid, rewards.get("1"), "1위");
                else if (i == 1) grantReward(uuid, rewards.get("2"), "2위");
                else if (i == 2) grantReward(uuid, rewards.get("3"), "3위");
                grantReward(uuid, rewards.get("participation"), "참가상");
            }
        }
        Bukkit.broadcast(ColorUtil.text("&6&l==============================================="));
        scores.clear();
        save();
        return true;
    }

    private void grantReward(UUID uuid, List<ItemStack> items, String label) {
        if (items == null || items.isEmpty()) return;
        Player p = Bukkit.getPlayer(uuid);
        if (p != null && p.isOnline()) {
            for (ItemStack item : items) {
                Map<Integer, ItemStack> leftover = p.getInventory().addItem(item.clone());
                leftover.values().forEach(rem -> p.getWorld().dropItemNaturally(p.getLocation(), rem));
            }
            p.sendMessage(ColorUtil.text("&6[낚시대회] &f" + label + " 보상이 지급되었습니다!"));
        } else {
            List<ItemStack> pending = pendingRewards.computeIfAbsent(uuid, k -> new ArrayList<>());
            for (ItemStack item : items) pending.add(item.clone());
        }
    }

    public void deliverPendingRewards(Player p) {
        List<ItemStack> items = pendingRewards.remove(p.getUniqueId());
        if (items == null || items.isEmpty()) return;
        for (ItemStack item : items) {
            Map<Integer, ItemStack> leftover = p.getInventory().addItem(item.clone());
            leftover.values().forEach(rem -> p.getWorld().dropItemNaturally(p.getLocation(), rem));
        }
        p.sendMessage(ColorUtil.text("&6[낚시대회] &f오프라인 동안 보관된 대회 보상이 지급되었습니다!"));
        save();
    }

    public void recordFish(UUID uuid, FishGrade grade, double length) {
        if (!active) return;
        switch (criteria) {
            case MAX_LENGTH -> scores.merge(uuid, length, Math::max);
            case HIGHEST_GRADE -> scores.merge(uuid, (double) grade.getTierScore(), Math::max);
            case GRADE_SCORE_SUM -> scores.merge(uuid, (double) grade.getTierScore(), Double::sum);
        }
    }

    public List<Map.Entry<UUID, Double>> getSortedRanking() {
        List<Map.Entry<UUID, Double>> list = new ArrayList<>(scores.entrySet());
        list.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        return list;
    }

    public String formatScore(double val) {
        return switch (criteria) {
            case MAX_LENGTH -> String.format("%.1fcm", val);
            case HIGHEST_GRADE -> {
                for (FishGrade g : FishGrade.values()) {
                    if (g.getTierScore() == (int) val) yield g.getColoredName();
                }
                yield String.valueOf((int) val);
            }
            case GRADE_SCORE_SUM -> String.format("%.0f점", val);
        };
    }

    public boolean isActive() { return active; }
    public long getRemainingSeconds() { return active ? Math.max(0, (endTimeMillis - System.currentTimeMillis()) / 1000L) : 0; }
    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int m) { this.durationMinutes = Math.max(1, m); save(); }
    public ContestCriteria getCriteria() { return criteria; }
    public void setCriteria(ContestCriteria c) { this.criteria = c; save(); }
    public List<ItemStack> getRewards(String key) { return rewards.computeIfAbsent(key, k -> new ArrayList<>()); }
    public void setRewards(String key, List<ItemStack> items) {
        List<ItemStack> clean = new ArrayList<>();
        for (ItemStack is : items) {
            if (is != null && !is.getType().isAir()) clean.add(is.clone());
        }
        rewards.put(key, clean);
        save();
    }
}
