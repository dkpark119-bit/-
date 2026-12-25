package com.customfishing.gui;

import com.customfishing.CustomFishingPlugin;
import com.customfishing.model.FishGrade;
import com.customfishing.model.RodData;
import com.customfishing.model.RodType;
import com.customfishing.util.ColorUtil;
import com.customfishing.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class RodConfigGui {
    public static void open(CustomFishingPlugin plugin, Player p, RodData rod) {
        GuiHolder holder = new GuiHolder(GuiType.ROD_CONFIG, rod.getId());
        Inventory inv = Bukkit.createInventory(holder, 27, ColorUtil.text("&8[ 낚시대 설정: " + rod.getId() + " ]"));
        holder.setInventory(inv);

        inv.setItem(10, new ItemBuilder(Material.ANVIL)
                .name("&e내구도 설정")
                .lore(
                        "&7현재: " + (rod.getMaxDurability() == 0 ? "&a무한 (0)" : "&f" + rod.getMaxDurability()),
                        "",
                        "&a[좌클릭] &f+10  &a[Shift+좌클릭] &f+100",
                        "&c[우클릭] &f-10  &c[Shift+우클릭] &f-100"
                ).build());

        inv.setItem(11, new ItemBuilder(Material.CLOCK)
                .name("&b기본 잡는 시간 감소")
                .lore(
                        "&7현재: &e" + String.format("%.1f%%", rod.getBaseSpeedBonus()),
                        "",
                        "&a[좌클릭] &f+1%  &a[Shift+좌클릭] &f+10%",
                        "&c[우클릭] &f-1%  &c[Shift+우클릭] &f-10%"
                ).build());

        inv.setItem(12, new ItemBuilder(Material.EMERALD)
                .name("&a기본 행운 (상위등급 보정)")
                .lore(
                        "&7현재: &e+" + String.format("%.1f%%", rod.getBaseLuckBonus()),
                        "",
                        "&a[좌클릭] &f+1%  &a[Shift+좌클릭] &f+10%",
                        "&c[우클릭] &f-1%  &c[Shift+우클릭] &f-10%"
                ).build());

        inv.setItem(13, new ItemBuilder(Material.GOLDEN_APPLE)
                .name("&6기본 물고기 2배 확률")
                .lore(
                        "&7현재: &e" + String.format("%.1f%%", rod.getBaseDoubleChance()),
                        "",
                        "&a[좌클릭] &f+1%  &a[Shift+좌클릭] &f+10%",
                        "&c[우클릭] &f-1%  &c[Shift+우클릭] &f-10%"
                ).build());

        if (rod.getType() == RodType.BASIC) {
            inv.setItem(14, new ItemBuilder(Material.ENCHANTED_BOOK)
                    .name("&d최대 강화 가능 횟수")
                    .lore(
                            "&7현재: &e" + rod.getMaxEnhances() + "회",
                            "",
                            "&a[좌클릭] &f+1회  &a[Shift+좌클릭] &f+5회",
                            "&c[우클릭] &f-1회  &c[Shift+우클릭] &f-5회"
                    ).build());
        } else {
            inv.setItem(14, new ItemBuilder(Material.NETHER_STAR)
                    .name("&d전용 등급 & 확률 설정")
                    .lore(
                            "&7특정 등급 낚시대는 강화가 불가능하며,",
                            "&7지정된 등급과 확률만 적용됩니다.",
                            "",
                            "&a[클릭] &f등급별 확률 설정 열기"
                    ).build());
        }

        inv.setItem(15, new ItemBuilder(Material.FISHING_ROD)
                .name("&a낚시대 지급 받기")
                .lore("&7현재 설정이 적용된 낚시대를 인벤토리로 받습니다.")
                .build());

        inv.setItem(16, new ItemBuilder(Material.BARRIER)
                .name("&c&l낚시대 삭제")
                .lore("&c[Shift+우클릭] &f이 낚시대 설정을 삭제합니다.")
                .build());

        p.openInventory(inv);
    }

    public static void openGradeChances(CustomFishingPlugin plugin, Player p, RodData rod) {
        GuiHolder holder = new GuiHolder(GuiType.ROD_GRADE_CHANCES, rod.getId());
        Inventory inv = Bukkit.createInventory(holder, 27, ColorUtil.text("&8[ 낚시대 등급 확률: " + rod.getId() + " ]"));
        holder.setInventory(inv);

        FishGrade[] grades = FishGrade.values();
        int[] slots = {10, 11, 12, 13, 14, 15, 16};
        for (int i = 0; i < grades.length; i++) {
            FishGrade g = grades[i];
            double chance = rod.getGradeChances().getOrDefault(g, 0.0);
            inv.setItem(slots[i], new ItemBuilder(g.getIcon())
                    .name(g.getColoredName() + " &f출현 확률")
                    .lore(
                            "&7현재: &e" + String.format("%.1f%%", chance) + (chance <= 0 ? " &c(안 잡힘)" : ""),
                            "",
                            "&a[좌클릭] &f+1%  &a[Shift+좌클릭] &f+10%",
                            "&c[우클릭] &f-1%  &c[Shift+우클릭] &f-10%"
                    ).build());
        }

        inv.setItem(22, new ItemBuilder(Material.ARROW).name("&e이전 메뉴로 돌아가기").build());
        p.openInventory(inv);
    }
}
