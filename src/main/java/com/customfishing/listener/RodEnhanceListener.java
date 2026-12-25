package com.customfishing.listener;

import com.customfishing.CustomFishingPlugin;
import com.customfishing.model.RodData;
import com.customfishing.model.ScrollType;
import com.customfishing.util.ColorUtil;
import com.customfishing.util.PdcKeys;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.Random;

public class RodEnhanceListener implements Listener {
    private final CustomFishingPlugin plugin;
    private final Random random = new Random();

    public RodEnhanceListener(CustomFishingPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        ItemStack cursor = e.getCursor();
        ItemStack target = e.getCurrentItem();

        if (!plugin.getRodManager().isEnhanceScroll(cursor)) return;
        RodData rodData = plugin.getRodManager().getRodDataFromItem(target);
        if (rodData == null) return;

        // 강화 시도 가로채기
        e.setCancelled(true);

        if (!rodData.getType().isEnhanceable()) {
            p.sendMessage(ColorUtil.text("&c[강화] &f특정 등급 낚시대는 강화할 수 없습니다!"));
            p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            return;
        }

        ItemMeta rodMeta = target.getItemMeta();
        ItemMeta scrollMeta = cursor.getItemMeta();
        if (rodMeta == null || scrollMeta == null) return;

        PdcKeys keys = plugin.getPdcKeys();
        PersistentDataContainer rodPdc = rodMeta.getPersistentDataContainer();
        PersistentDataContainer scrollPdc = scrollMeta.getPersistentDataContainer();

        int curEnhance = rodPdc.getOrDefault(keys.rodEnhanceCount, PersistentDataType.INTEGER, 0);
        if (curEnhance >= rodData.getMaxEnhances()) {
            p.sendMessage(ColorUtil.text("&c[강화] &f이미 최대 강화 횟수(" + rodData.getMaxEnhances() + "회)에 도달했습니다!"));
            p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            return;
        }

        ScrollType scrollType = ScrollType.valueOf(scrollPdc.get(keys.scrollType, PersistentDataType.STRING));
        double success = scrollPdc.getOrDefault(keys.scrollSuccess, PersistentDataType.DOUBLE, 50.0);
        double fail = scrollPdc.getOrDefault(keys.scrollFail, PersistentDataType.DOUBLE, 40.0);
        double destroy = scrollPdc.getOrDefault(keys.scrollDestroy, PersistentDataType.DOUBLE, 10.0);
        double amount = scrollPdc.getOrDefault(keys.scrollAmount, PersistentDataType.DOUBLE, 2.0);

        // 강화서 1장 소모
        if (cursor.getAmount() > 1) {
            cursor.setAmount(cursor.getAmount() - 1);
            e.getView().setCursor(cursor);
        } else {
            e.getView().setCursor(null);
        }

        double total = success + fail + destroy;
        double roll = random.nextDouble() * (total > 0 ? total : 100.0);

        if (roll < success) {
            // 성공
            rodPdc.set(keys.rodEnhanceCount, PersistentDataType.INTEGER, curEnhance + 1);
            switch (scrollType) {
                case SPEED -> {
                    double cur = rodPdc.getOrDefault(keys.rodBonusSpeed, PersistentDataType.DOUBLE, 0.0);
                    rodPdc.set(keys.rodBonusSpeed, PersistentDataType.DOUBLE, cur + amount);
                }
                case DOUBLE -> {
                    double cur = rodPdc.getOrDefault(keys.rodBonusDouble, PersistentDataType.DOUBLE, 0.0);
                    rodPdc.set(keys.rodBonusDouble, PersistentDataType.DOUBLE, cur + amount);
                }
                case LUCK -> {
                    double cur = rodPdc.getOrDefault(keys.rodBonusLuck, PersistentDataType.DOUBLE, 0.0);
                    rodPdc.set(keys.rodBonusLuck, PersistentDataType.DOUBLE, cur + amount);
                }
            }
            target.setItemMeta(rodMeta);
            plugin.getRodManager().updateRodVisuals(target, rodData);
            p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.4f);
            p.sendMessage(ColorUtil.text("&a&l[강화 성공!] &f" + rodData.getId() + " &e(+" + (curEnhance + 1) + ") "
                    + scrollType.getColor() + "+" + String.format("%.1f%%", amount)));
        } else if (roll < success + fail) {
            // 실패 (유지)
            p.playSound(p.getLocation(), Sound.BLOCK_ANVIL_LAND, 0.7f, 0.7f);
            p.sendMessage(ColorUtil.text("&7&l[강화 실패] &f강화에 실패하여 강화서만 소모되었습니다."));
        } else {
            // 파괴
            e.setCurrentItem(null);
            p.playSound(p.getLocation(), Sound.ENTITY_ITEM_BREAK, 1.2f, 0.6f);
            p.sendMessage(ColorUtil.text("&c&l[강화 파괴!] &f강화 도중 &e" + rodData.getId() + "&f이(가) 파괴되었습니다..."));
        }
    }
}
