package com.customfishing.gui;

import com.customfishing.CustomFishingPlugin;
import com.customfishing.manager.CodexManager;
import com.customfishing.model.FishData;
import com.customfishing.util.ColorUtil;
import com.customfishing.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CodexGui {
    public static void open(CustomFishingPlugin plugin, Player p, int page) {
        GuiHolder holder = new GuiHolder(GuiType.CODEX, "", page);
        Inventory inv = Bukkit.createInventory(holder, 54, ColorUtil.text("&8[ 물고기 도감 - " + (page + 1) + "페이지 ]"));
        holder.setInventory(inv);

        List<FishData> allFish = new ArrayList<>(plugin.getFishManager().getAllFish());
        allFish.sort(Comparator.comparingInt(f -> f.getGrade().getTierScore()));

        int start = page * 45;
        for (int i = 0; i < 45 && (start + i) < allFish.size(); i++) {
            FishData fish = allFish.get(start + i);
            CodexManager.FishRecord rec = plugin.getCodexManager().getRecord(p.getUniqueId(), fish.getId());
            if (rec != null) {
                inv.setItem(i, new ItemBuilder(fish.getIcon())
                        .name(fish.getGrade().getColorCode() + "[" + fish.getGrade().getDisplayName() + "] &f" + fish.getId())
                        .lore(
                                "&a✔ 해금 완료",
                                "&7포획 횟수: &e" + rec.count + "마리",
                                "&7최고 길이: &b" + String.format("%.1fcm", rec.maxLength),
                                "&7길이 범위: &f" + String.format("%.1f ~ %.1fcm", fish.getMinLength(), fish.getMaxLength())
                        ).build());
            } else {
                inv.setItem(i, new ItemBuilder(Material.GRAY_DYE)
                        .name("&8[???] &7미발견 물고기")
                        .lore(
                                "&7등급: " + fish.getGrade().getColoredName(),
                                "&c✘ 아직 잡지 못한 물고기입니다."
                        ).build());
            }
        }

        if (page > 0) inv.setItem(45, new ItemBuilder(Material.ARROW).name("&e이전 페이지").build());
        inv.setItem(49, new ItemBuilder(Material.BOOK)
                .name("&b도감 진행도")
                .lore("&f" + plugin.getCodexManager().getUnlockedCount(p.getUniqueId()) + " / " + allFish.size() + " 종 해금")
                .build());
        if (start + 45 < allFish.size()) inv.setItem(53, new ItemBuilder(Material.ARROW).name("&e다음 페이지").build());

        p.openInventory(inv);
    }
}
