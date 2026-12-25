package com.customfishing.gui;

import com.customfishing.CustomFishingPlugin;
import com.customfishing.manager.ContestManager;
import com.customfishing.util.ColorUtil;
import com.customfishing.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class ContestConfigGui {
    public static void open(CustomFishingPlugin plugin, Player p) {
        GuiHolder holder = new GuiHolder(GuiType.CONTEST_CONFIG);
        Inventory inv = Bukkit.createInventory(holder, 27, ColorUtil.text("&8[ 낚시대회 설정 ]"));
        holder.setInventory(inv);

        ContestManager cm = plugin.getContestManager();

        inv.setItem(10, new ItemBuilder(Material.CLOCK)
                .name("&e대회 기간 설정")
                .lore(
                        "&7현재: &f" + cm.getDurationMinutes() + "분",
                        "",
                        "&a[좌클릭] &f+1분  &a[Shift+좌클릭] &f+10분",
                        "&c[우클릭] &f-1분  &c[Shift+우클릭] &f-10분"
                ).build());

        inv.setItem(11, new ItemBuilder(Material.COMPASS)
                .name("&b순위 산정 기준")
                .lore(
                        "&7현재: &e" + cm.getCriteria().getDisplayName(),
                        "",
                        "&a[클릭] &f다음 기준으로 전환"
                ).build());

        inv.setItem(12, new ItemBuilder(Material.GOLD_BLOCK)
                .name("&61위 보상 설정")
                .lore("&7등록된 아이템: &e" + cm.getRewards("1").size() + "개", "&a[클릭] &f보상 창 열기")
                .build());

        inv.setItem(13, new ItemBuilder(Material.IRON_BLOCK)
                .name("&f2위 보상 설정")
                .lore("&7등록된 아이템: &e" + cm.getRewards("2").size() + "개", "&a[클릭] &f보상 창 열기")
                .build());

        inv.setItem(14, new ItemBuilder(Material.COPPER_BLOCK)
                .name("&c3위 보상 설정")
                .lore("&7등록된 아이템: &e" + cm.getRewards("3").size() + "개", "&a[클릭] &f보상 창 열기")
                .build());

        inv.setItem(15, new ItemBuilder(Material.CHEST)
                .name("&a참가상 보상 설정")
                .lore("&7등록된 아이템: &e" + cm.getRewards("participation").size() + "개", "&a[클릭] &f보상 창 열기")
                .build());

        if (cm.isActive()) {
            inv.setItem(16, new ItemBuilder(Material.REDSTONE_BLOCK)
                    .name("&c&l대회 즉시 종료")
                    .lore("&7남은 시간: &e" + cm.getRemainingSeconds() + "초", "&c클릭하여 종료 및 보상 지급")
                    .build());
        } else {
            inv.setItem(16, new ItemBuilder(Material.EMERALD_BLOCK)
                    .name("&a&l대회 시작")
                    .lore("&7설정한 기간과 기준으로 대회를 시작합니다.")
                    .build());
        }

        p.openInventory(inv);
    }

    public static void openRewardEditor(CustomFishingPlugin plugin, Player p, String key, String label) {
        GuiHolder holder = new GuiHolder(GuiType.CONTEST_REWARD, key);
        Inventory inv = Bukkit.createInventory(holder, 27, ColorUtil.text("&8[ " + label + " 보상 - 닫으면 저장 ]"));
        holder.setInventory(inv);

        List<ItemStack> list = plugin.getContestManager().getRewards(key);
        for (int i = 0; i < Math.min(27, list.size()); i++) {
            inv.setItem(i, list.get(i).clone());
        }
        p.openInventory(inv);
    }
}
