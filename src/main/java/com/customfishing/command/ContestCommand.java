package com.customfishing.command;

import com.customfishing.CustomFishingPlugin;
import com.customfishing.gui.ContestConfigGui;
import com.customfishing.manager.ContestManager;
import com.customfishing.util.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class ContestCommand implements CommandExecutor, TabCompleter {
    private final CustomFishingPlugin plugin;

    public ContestCommand(CustomFishingPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        ContestManager cm = plugin.getContestManager();

        if (args.length == 0) {
            if (!cm.isActive()) {
                sender.sendMessage(ColorUtil.text("&6[낚시대회] &7현재 진행 중인 낚시대회가 없습니다."));
                return true;
            }
            sender.sendMessage(ColorUtil.text("&6&l[ 진행 중인 낚시대회 ]"));
            sender.sendMessage(ColorUtil.text("&e▪ 남은 시간: &f" + cm.getRemainingSeconds() + "초 &7| &e기준: &f" + cm.getCriteria().getDisplayName()));
            List<Map.Entry<UUID, Double>> ranking = cm.getSortedRanking();
            if (ranking.isEmpty()) {
                sender.sendMessage(ColorUtil.text("&7아직 기록된 참가자가 없습니다."));
            } else {
                for (int i = 0; i < Math.min(5, ranking.size()); i++) {
                    Map.Entry<UUID, Double> e = ranking.get(i);
                    OfflinePlayer op = Bukkit.getOfflinePlayer(e.getKey());
                    String name = op.getName() != null ? op.getName() : "알수없음";
                    sender.sendMessage(ColorUtil.text("&e" + (i + 1) + "위 &f" + name + " &7- &b" + cm.formatScore(e.getValue())));
                }
            }
            return true;
        }

        if (!sender.hasPermission("customfishing.admin")) {
            sender.sendMessage(ColorUtil.text("&c권한이 없습니다."));
            return true;
        }

        switch (args[0]) {
            case "설정" -> {
                if (sender instanceof Player p) ContestConfigGui.open(plugin, p);
            }
            case "시작" -> {
                if (!cm.startContest()) sender.sendMessage(ColorUtil.text("&c이미 대회가 진행 중입니다."));
            }
            case "종료" -> {
                if (!cm.endContest()) sender.sendMessage(ColorUtil.text("&c진행 중인 대회가 없습니다."));
            }
            default -> sender.sendMessage(ColorUtil.text("&e/낚시대회 [설정|시작|종료]"));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1 && sender.hasPermission("customfishing.admin")) {
            return Arrays.asList("설정", "시작", "종료");
        }
        return Collections.emptyList();
    }
}
