package com.customfishing.command;

import com.customfishing.CustomFishingPlugin;
import com.customfishing.gui.*;
import com.customfishing.model.FishData;
import com.customfishing.model.FishingZone;
import com.customfishing.util.ColorUtil;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class FishingCommand implements CommandExecutor, TabCompleter {
    private final CustomFishingPlugin plugin;

    public FishingCommand(CustomFishingPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage("플레이어만 사용할 수 있는 명령어입니다.");
            return true;
        }

        if (args.length == 0) {
            MainMenuGui.open(plugin, p);
            return true;
        }

        String sub = args[0];
        if (sub.equalsIgnoreCase("상점") || sub.equalsIgnoreCase("shop")) {
            ShopGui.open(plugin, p);
            return true;
        }
        if (sub.equalsIgnoreCase("도감") || sub.equalsIgnoreCase("codex")) {
            CodexGui.open(plugin, p, 0);
            return true;
        }

        // 이하 관리자 명령어
        if (!p.hasPermission("customfishing.admin")) {
            p.sendMessage(ColorUtil.text("&c권한이 없습니다."));
            return true;
        }

        if (sub.equalsIgnoreCase("설정") || sub.equalsIgnoreCase("config")) {
            if (args.length == 1) {
                GlobalConfigGui.open(plugin, p);
            } else {
                String fishName = args[1];
                FishData fish = plugin.getFishManager().getOrCreateFish(fishName);
                FishConfigGui.open(plugin, p, fish);
            }
            return true;
        }

        if (sub.equalsIgnoreCase("지역") || sub.equalsIgnoreCase("zone")) {
            handleZone(p, args);
            return true;
        }

        sendHelp(p);
        return true;
    }

    private void handleZone(Player p, String[] args) {
        if (args.length < 2) {
            p.sendMessage(ColorUtil.text("&e[낚시 지역] &f/낚시 지역 <도구|생성|설정|삭제|목록> [지역이름]"));
            return;
        }
        String action = args[1];
        switch (action) {
            case "도구" -> {
                p.getInventory().addItem(plugin.getZoneManager().createZoneTool());
                p.sendMessage(ColorUtil.text("&a[낚시 지역] &f지역 지정용 나무 삽을 지급했습니다. (좌클릭 Pos1 / 우클릭 Pos2)"));
            }
            case "생성" -> {
                if (args.length < 3) {
                    p.sendMessage(ColorUtil.text("&c사용법: /낚시 지역 생성 <지역이름>"));
                    return;
                }
                Location p1 = plugin.getZoneManager().getPos1(p.getUniqueId());
                Location p2 = plugin.getZoneManager().getPos2(p.getUniqueId());
                if (p1 == null || p2 == null || !Objects.equals(p1.getWorld(), p2.getWorld())) {
                    p.sendMessage(ColorUtil.text("&c먼저 나무 삽으로 같은 월드 내 지점 1과 지점 2를 모두 지정하세요."));
                    return;
                }
                plugin.getZoneManager().createZone(args[2], p1, p2);
                p.sendMessage(ColorUtil.text("&a[낚시 지역] &f'" + args[2] + "' 지역이 생성되었습니다. &e/낚시 지역 설정 " + args[2]));
            }
            case "설정" -> {
                if (args.length < 3) {
                    p.sendMessage(ColorUtil.text("&c사용법: /낚시 지역 설정 <지역이름>"));
                    return;
                }
                FishingZone zone = plugin.getZoneManager().getZone(args[2]);
                if (zone == null) {
                    p.sendMessage(ColorUtil.text("&c존재하지 않는 낚시 지역입니다: " + args[2]));
                    return;
                }
                ZoneConfigGui.open(plugin, p, zone, 0);
            }
            case "삭제" -> {
                if (args.length < 3) {
                    p.sendMessage(ColorUtil.text("&c사용법: /낚시 지역 삭제 <지역이름>"));
                    return;
                }
                if (plugin.getZoneManager().deleteZone(args[2])) {
                    p.sendMessage(ColorUtil.text("&c[낚시 지역] &f'" + args[2] + "' 지역이 삭제되었습니다."));
                } else {
                    p.sendMessage(ColorUtil.text("&c존재하지 않는 지역입니다."));
                }
            }
            case "목록" -> {
                p.sendMessage(ColorUtil.text("&e[낚시 지역 목록]"));
                for (FishingZone z : plugin.getZoneManager().getAllZones()) {
                    p.sendMessage(ColorUtil.text("&7- &f" + z.getName() + " &8(" + z.getWorldName()
                            + " X:" + z.getMinX() + "~" + z.getMaxX() + " Z:" + z.getMinZ() + "~" + z.getMaxZ() + ")"));
                }
            }
            default -> p.sendMessage(ColorUtil.text("&e[낚시 지역] &f/낚시 지역 <도구|생성|설정|삭제|목록> [지역이름]"));
        }
    }

    private void sendHelp(Player p) {
        p.sendMessage(ColorUtil.text("&b&l[ 낚시 명령어 ]"));
        p.sendMessage(ColorUtil.text("&e/낚시 &7- 메인 메뉴 (도감/상점/대회)"));
        p.sendMessage(ColorUtil.text("&e/낚시 설정 [물고기이름] &7- 전역 또는 개별 물고기 설정 GUI"));
        p.sendMessage(ColorUtil.text("&e/낚시 지역 <도구|생성|설정|삭제|목록> &7- 낚시 지역 관리"));
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            List<String> list = new ArrayList<>(Arrays.asList("상점", "도감"));
            if (sender.hasPermission("customfishing.admin")) {
                list.addAll(Arrays.asList("설정", "지역"));
            }
            return list;
        }
        if (args.length == 2 && args[0].equals("설정") && sender.hasPermission("customfishing.admin")) {
            return plugin.getFishManager().getAllFish().stream().map(FishData::getId).toList();
        }
        if (args.length == 2 && args[0].equals("지역") && sender.hasPermission("customfishing.admin")) {
            return Arrays.asList("도구", "생성", "설정", "삭제", "목록");
        }
        if (args.length == 3 && args[0].equals("지역") && (args[1].equals("설정") || args[1].equals("삭제"))) {
            return plugin.getZoneManager().getAllZones().stream().map(FishingZone::getName).toList();
        }
        return Collections.emptyList();
    }
}
