package com.customfishing.listener;

import com.customfishing.CustomFishingPlugin;
import com.customfishing.util.ColorUtil;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

public class ZoneToolListener implements Listener {
    private final CustomFishingPlugin plugin;

    public ZoneToolListener(CustomFishingPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND) return;
        Player p = e.getPlayer();
        if (!plugin.getZoneManager().isZoneTool(e.getItem())) return;
        if (!p.hasPermission("customfishing.admin")) return;

        Block block = e.getClickedBlock();
        if (block == null) return;

        if (e.getAction() == Action.LEFT_CLICK_BLOCK) {
            e.setCancelled(true);
            plugin.getZoneManager().setPos1(p.getUniqueId(), block.getLocation());
            p.sendMessage(ColorUtil.text("&a[낚시 지역] &f지점 1 설정 완료: &eX=" + block.getX() + ", Z=" + block.getZ()));
        } else if (e.getAction() == Action.RIGHT_CLICK_BLOCK) {
            e.setCancelled(true);
            plugin.getZoneManager().setPos2(p.getUniqueId(), block.getLocation());
            p.sendMessage(ColorUtil.text("&b[낚시 지역] &f지점 2 설정 완료: &eX=" + block.getX() + ", Z=" + block.getZ()));
        }
    }
}
