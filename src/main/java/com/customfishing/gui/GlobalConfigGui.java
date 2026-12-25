package com.customfishing.gui;

import com.customfishing.CustomFishingPlugin;
import com.customfishing.model.FishGrade;
import com.customfishing.util.ColorUtil;
import com.customfishing.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class GlobalConfigGui {
    public static void open(CustomFishingPlugin plugin, Player p) {
        GuiHolder holder = new GuiHolder(GuiType.GLOBAL_CONFIG);
        Inventory inv = Bukkit.createInventory(holder, 27, ColorUtil.text("&8[ 낚시 전역 설정 ]"));
        holder.setInventory(inv);

        FishGrade[] grades = FishGrade.values();
        double total = 0;
        for (FishGrade g : grades) total += plugin.getConfigManager().getGradeChance(g);

        int[] slots = {10, 11, 12, 13, 14, 15, 16};
        for (int i = 0; i < grades.length; i++) {
            FishGrade g = grades[i];
            double chance = plugin.getConfigManager().getGradeChance(g);
            inv.setItem(slots[i], new ItemBuilder(g.getIcon())
                    .name(g.getColoredName() + " &f등급 확률")
                    .lore(
                            "&7현재 확률 가중치: &e" + String.format("%.1f%%", chance),
                            "&7전체 합계: &f" + String.format("%.1f%%", total),
                            "",
                            "&a[좌클릭] &f+1%  &a[Shift+좌클릭] &f+10%",
                            "&c[우클릭] &f-1%  &c[Shift+우클릭] &f-10%"
                    )
                    .build());
        }

        inv.setItem(22, new ItemBuilder(Material.ENDER_CHEST)
                .name("&e&l보물(TREASURE) 아이템 관리")
                .lore(
                        "&7등록된 보물 아이템: &e" + plugin.getConfigManager().getTreasureItems().size() + "개",
                        "",
                        "&a클릭하여 보물 아이템 창 열기",
                        "&7(아이템을 넣고 창을 닫으면 자동 저장됩니다)"
                )
                .build());

        p.openInventory(inv);
    }

    public static void openTreasureEditor(CustomFishingPlugin plugin, Player p) {
        GuiHolder holder = new GuiHolder(GuiType.TREASURE_ITEMS);
        Inventory inv = Bukkit.createInventory(holder, 54, ColorUtil.text("&8[ 보물 아이템 등록 - 닫으면 저장 ]"));
        holder.setInventory(inv);

        List<ItemStack> items = plugin.getConfigManager().getTreasureItems();
        for (int i = 0; i < Math.min(54, items.size()); i++) {
            inv.setItem(i, items.get(i).clone());
        }
        p.openInventory(inv);
    }
}
