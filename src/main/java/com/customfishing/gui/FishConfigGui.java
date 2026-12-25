package com.customfishing.gui;

import com.customfishing.CustomFishingPlugin;
import com.customfishing.model.FishData;
import com.customfishing.util.ColorUtil;
import com.customfishing.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class FishConfigGui {
    public static void open(CustomFishingPlugin plugin, Player p, FishData fish) {
        GuiHolder holder = new GuiHolder(GuiType.FISH_CONFIG, fish.getId());
        Inventory inv = Bukkit.createInventory(holder, 27, ColorUtil.text("&8[ 물고기 설정: " + fish.getId() + " ]"));
        holder.setInventory(inv);

        inv.setItem(10, new ItemBuilder(fish.getGrade().getIcon())
                .name("&e등급 설정")
                .lore("&7현재 등급: " + fish.getGrade().getColoredName(), "", "&a[클릭] &f다음 등급으로 변경")
                .build());

        inv.setItem(11, new ItemBuilder(Material.STRING)
                .name("&b최소 길이 설정")
                .lore(
                        "&7현재: &e" + String.format("%.1fcm", fish.getMinLength()),
                        "",
                        "&a[좌클릭] &f+1cm  &a[Shift+좌클릭] &f+10cm",
                        "&c[우클릭] &f-1cm  &c[Shift+우클릭] &f-10cm"
                ).build());

        inv.setItem(12, new ItemBuilder(Material.LEAD)
                .name("&b최대 길이 설정")
                .lore(
                        "&7현재: &e" + String.format("%.1fcm", fish.getMaxLength()),
                        "",
                        "&a[좌클릭] &f+1cm  &a[Shift+좌클릭] &f+10cm",
                        "&c[우클릭] &f-1cm  &c[Shift+우클릭] &f-10cm"
                ).build());

        inv.setItem(13, new ItemBuilder(Material.GOLD_NUGGET)
                .name("&6최소 길이 기본 가격")
                .lore(
                        "&7현재: &a" + String.format("%,.0f원", fish.getMinPrice()),
                        "",
                        "&a[좌클릭] &f+100원  &a[Shift+좌클릭] &f+1,000원",
                        "&c[우클릭] &f-100원  &c[Shift+우클릭] &f-1,000원"
                ).build());

        inv.setItem(14, new ItemBuilder(Material.GOLD_INGOT)
                .name("&6최대 길이 가격")
                .lore(
                        "&7현재: &a" + String.format("%,.0f원", fish.getMaxPrice()),
                        "&7(최소~최대 길이 사이는 선형 비례 가격 적용)",
                        "",
                        "&a[좌클릭] &f+100원  &a[Shift+좌클릭] &f+1,000원",
                        "&c[우클릭] &f-100원  &c[Shift+우클릭] &f-1,000원"
                ).build());

        inv.setItem(15, new ItemBuilder(fish.getIcon())
                .name("&d물고기 아이콘 설정")
                .lore(
                        "&7현재 아이콘: &f" + fish.getIcon().getType().name(),
                        "",
                        "&a[클릭] &f커서에 든 아이템(또는 손에 든 아이템)으로 변경"
                ).build());

        inv.setItem(16, new ItemBuilder(Material.BARRIER)
                .name("&c&l물고기 삭제")
                .lore("&c[Shift+우클릭] &f이 물고기를 영구 삭제합니다.")
                .build());

        p.openInventory(inv);
    }
}
