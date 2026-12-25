package com.customfishing.listener;

import com.customfishing.CustomFishingPlugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {
    private final CustomFishingPlugin plugin;

    public PlayerJoinListener(CustomFishingPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        plugin.getContestManager().deliverPendingRewards(e.getPlayer());
    }
}
