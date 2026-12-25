package com.customfishing.gui;

import com.customfishing.CustomFishingPlugin;
import com.customfishing.util.ColorUtil;
import com.customfishing.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class ShopGui {
    public static void open(CustomFishingPlugin plugin, Player p) {
        GuiHolder holder = new GuiHolder(GuiType.SHOP);
        Inventory inv = Bukkit.createInventory(holder, 54, ColorUtil.text("&8[ 물고기 판매 상점 ]"));
        holder.setInventory(inv);

        for (int i = 45; i < 54; i++) {
            inv.setItem(i, new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).name(" ").build());
        }

        inv.setItem(48, new ItemBuilder(Material.EMERALD_BLOCK)
                .name("&a&l올려둔 물고기 판매")
                .lore("&7위 칸에 올려둔 물고기만 판매합니다.")
                .build());

        inv.setItem(50, new ItemBuilder(Material.GOLD_BLOCK)
                .name("&6&l인벤토리 물고기 모두 판매")
                .lore("&7상점 칸 + 내 인벤토리의 모든 물고기를 일괄 판매합니다.")
                .build());

        p.openInventory(inv);
    }
}
