package com.customfishing.command;

import com.customfishing.CustomFishingPlugin;
import com.customfishing.gui.RodConfigGui;
import com.customfishing.model.RodData;
import com.customfishing.model.RodType;
import com.customfishing.model.ScrollType;
import com.customfishing.util.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class RodCommand implements CommandExecutor, TabCompleter {
    private final CustomFishingPlugin plugin;

    public RodCommand(CustomFishingPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("customfishing.admin")) {
            sender.sendMessage(ColorUtil.text("&c권한이 없습니다."));
            return true;
        }
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0]) {
            case "생성" -> {
                if (args.length < 3) {
                    sender.sendMessage(ColorUtil.text("&c사용법: /낚시대 생성 <기본|등급> <이름>"));
                    return true;
                }
                RodType type = RodType.fromInput(args[1]);
                if (type == null) {
                    sender.sendMessage(ColorUtil.text("&c종류는 '기본' 또는 '등급'으로 입력하세요."));
                    return true;
                }
                RodData data = plugin.getRodManager().createRod(args[2], type);
                sender.sendMessage(ColorUtil.text("&a[낚시대] &f" + type.getDisplayName() + " '" + data.getId() + "' 생성 완료!"));
                if (sender instanceof Player p) {
                    RodConfigGui.open(plugin, p, data);
                }
            }
            case "설정" -> {
                if (!(sender instanceof Player p)) return true;
                if (args.length < 2) {
                    p.sendMessage(ColorUtil.text("&c사용법: /낚시대 설정 <이름>"));
                    return true;
                }
                RodData rod = plugin.getRodManager().getRod(args[1]);
                if (rod == null) {
                    p.sendMessage(ColorUtil.text("&c존재하지 않는 낚시대입니다: " + args[1]));
                    return true;
                }
                RodConfigGui.open(plugin, p, rod);
            }
            case "지급" -> {
                if (args.length < 2) {
                    sender.sendMessage(ColorUtil.text("&c사용법: /낚시대 지급 <이름> [플레이어]"));
                    return true;
                }
                RodData rod = plugin.getRodManager().getRod(args[1]);
                if (rod == null) {
                    sender.sendMessage(ColorUtil.text("&c존재하지 않는 낚시대입니다."));
                    return true;
                }
                Player target = args.length >= 3 ? Bukkit.getPlayer(args[2]) : (sender instanceof Player p ? p : null);
                if (target == null) {
                    sender.sendMessage(ColorUtil.text("&c대상 플레이어를 찾을 수 없습니다."));
                    return true;
                }
                target.getInventory().addItem(plugin.getRodManager().createRodItem(rod));
                sender.sendMessage(ColorUtil.text("&a[낚시대] &f" + target.getName() + "님에게 '" + rod.getId() + "' 지급 완료."));
            }
            case "강화서" -> {
                if (!(sender instanceof Player p)) return true;
                if (args.length < 6) {
                    p.sendMessage(ColorUtil.text("&c사용법: /낚시대 강화서 <시간|두배|행운> <성공%> <실패%> <파괴%> <증가수치> [수량]"));
                    return true;
                }
                ScrollType type = ScrollType.fromInput(args[1]);
                if (type == null) {
                    p.sendMessage(ColorUtil.text("&c종류는 '시간', '두배', '행운' 중 하나를 입력하세요."));
                    return true;
                }
                try {
                    double success = Double.parseDouble(args[2]);
                    double fail = Double.parseDouble(args[3]);
                    double destroy = Double.parseDouble(args[4]);
                    double amount = Double.parseDouble(args[5]);
                    int count = args.length >= 7 ? Integer.parseInt(args[6]) : 1;
                    p.getInventory().addItem(plugin.getRodManager().createEnhanceScroll(type, success, fail, destroy, amount, count));
                    p.sendMessage(ColorUtil.text("&a[강화서] &f" + type.getDisplayName() + " " + count + "장을 지급했습니다."));
                } catch (NumberFormatException ex) {
                    p.sendMessage(ColorUtil.text("&c확률, 증가수치, 수량은 숫자로 입력하세요."));
                }
            }
            default -> sendHelp(sender);
        }
        return true;
    }

    private void sendHelp(CommandSender s) {
        s.sendMessage(ColorUtil.text("&b&l[ 낚시대 명령어 ]"));
        s.sendMessage(ColorUtil.text("&e/낚시대 생성 <기본|등급> <이름>"));
        s.sendMessage(ColorUtil.text("&e/낚시대 설정 <이름>"));
        s.sendMessage(ColorUtil.text("&e/낚시대 지급 <이름> [플레이어]"));
        s.sendMessage(ColorUtil.text("&e/낚시대 강화서 <시간|두배|행운> <성공%> <실패%> <파괴%> <증가수치> [수량]"));
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String alias, @NotNull String[] args) {
        if (!sender.hasPermission("customfishing.admin")) return Collections.emptyList();
        if (args.length == 1) return Arrays.asList("생성", "설정", "지급", "강화서");
        if (args.length == 2 && args[0].equals("생성")) return Arrays.asList("기본", "등급");
        if (args.length == 2 && (args[0].equals("설정") || args[0].equals("지급"))) {
            return plugin.getRodManager().getAllRods().stream().map(RodData::getId).toList();
        }
        if (args.length == 2 && args[0].equals("강화서")) return Arrays.asList("시간", "두배", "행운");
        return Collections.emptyList();
    }
}
