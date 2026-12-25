package com.customfishing.gui;

import com.customfishing.CustomFishingPlugin;
import com.customfishing.util.ColorUtil;
import com.customfishing.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class MainMenuGui {
    public static void open(CustomFishingPlugin plugin, Player p) {
        GuiHolder holder = new GuiHolder(GuiType.MAIN_MENU);
        Inventory inv = Bukkit.createInventory(holder, 27, ColorUtil.text("&8[ 낚시 메인 메뉴 ]"));
        holder.setInventory(inv);

        int unlocked = plugin.getCodexManager().getUnlockedCount(p.getUniqueId());
        int total = plugin.getFishManager().getAllFish().size();

        inv.setItem(11, new ItemBuilder(Material.BOOK)
                .name("&b&l물고기 도감")
                .lore("&7해금 현황: &e" + unlocked + " / " + total, "", "&a클릭하여 도감 열기")
                .build());

        inv.setItem(13, new ItemBuilder(Material.GOLD_INGOT)
                .name("&6&l물고기 판매 상점")
                .lore("&7잡은 물고기를 판매해 돈을 받습니다.", "", "&a클릭하여 상점 열기")
                .build());

        String status = plugin.getContestManager().isActive()
                ? "&a진행 중 &7(남은 시간: " + plugin.getContestManager().getRemainingSeconds() + "초)"
                : "&7현재 진행 중인 대회가 없습니다.";
        inv.setItem(15, new ItemBuilder(Material.NETHER_STAR)
                .name("&e&l낚시대회 정보")
                .lore(status, "", "&a클릭하여 순위 보기")
                .build());

        p.openInventory(inv);
    }
}
