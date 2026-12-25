package com.customfishing.gui;

import com.customfishing.CustomFishingPlugin;
import com.customfishing.model.FishData;
import com.customfishing.model.FishingZone;
import com.customfishing.util.ColorUtil;
import com.customfishing.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.ArrayList;
import java.util.List;

public class ZoneConfigGui {
    public static void open(CustomFishingPlugin plugin, Player p, FishingZone zone, int page) {
        GuiHolder holder = new GuiHolder(GuiType.ZONE_CONFIG, zone.getName(), page);
        Inventory inv = Bukkit.createInventory(holder, 54, ColorUtil.text("&8[ 지역 물고기 설정: " + zone.getName() + " ]"));
        holder.setInventory(inv);

        List<FishData> allFish = new ArrayList<>(plugin.getFishManager().getAllFish());
        int start = page * 45;
        for (int i = 0; i < 45 && (start + i) < allFish.size(); i++) {
            FishData fish = allFish.get(start + i);
            boolean enabled = zone.getAllowedFish().contains(fish.getId());
            inv.setItem(i, new ItemBuilder(enabled ? fish.getIcon() : new ItemBuilder(Material.GRAY_DYE).build())
                    .name((enabled ? "&a[출현 ON] " : "&c[출현 OFF] ") + fish.getGrade().getColorCode() + fish.getId())
                    .lore(
                            "&7등급: " + fish.getGrade().getColoredName(),
                            "&7상태: " + (enabled ? "&a이 지역에서 출현함" : "&7출현 안 함"),
                            "",
                            "&e클릭하여 ON/OFF 전환"
                    ).build());
        }

        if (page > 0) {
            inv.setItem(45, new ItemBuilder(Material.ARROW).name("&e이전 페이지").build());
        }
        inv.setItem(49, new ItemBuilder(Material.PAPER)
                .name("&f지역 정보")
                .lore(
                        "&7월드: &f" + zone.getWorldName(),
                        "&7X: &e" + zone.getMinX() + " ~ " + zone.getMaxX(),
                        "&7Z: &e" + zone.getMinZ() + " ~ " + zone.getMaxZ(),
                        "&7(선택된 물고기가 없으면 전체 물고기 출현)"
                ).build());
        if (start + 45 < allFish.size()) {
            inv.setItem(53, new ItemBuilder(Material.ARROW).name("&e다음 페이지").build());
        }

        p.openInventory(inv);
    }
}
