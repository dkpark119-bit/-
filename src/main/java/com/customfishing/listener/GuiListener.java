package com.customfishing.listener;

import com.customfishing.CustomFishingPlugin;
import com.customfishing.gui.*;
import com.customfishing.manager.ContestManager;
import com.customfishing.model.*;
import com.customfishing.util.ClickDelta;
import com.customfishing.util.ColorUtil;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class GuiListener implements Listener {
    private final CustomFishingPlugin plugin;

    public GuiListener(CustomFishingPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (!(e.getInventory().getHolder() instanceof GuiHolder holder)) return;

        GuiType type = holder.getType();

        // 보물 등록 창 / 대회 보상 등록 창은 자유롭게 아이템 입출고 허용
        if (type == GuiType.TREASURE_ITEMS || type == GuiType.CONTEST_REWARD) {
            return;
        }

        // 판매 상점: 상단 0~44칸 및 플레이어 인벤토리는 자유롭게 이동, 45~53 버튼만 막기
        if (type == GuiType.SHOP) {
            if (e.getClickedInventory() == e.getInventory() && e.getSlot() >= 45) {
                e.setCancelled(true);
                if (e.getSlot() == 48) {
                    sellShopSlotItems(p, e.getInventory());
                } else if (e.getSlot() == 50) {
                    sellAllFish(p, e.getInventory());
                }
            }
            return;
        }

        // 그 외 모든 설정/메뉴 GUI는 클릭 취소
        e.setCancelled(true);
        if (e.getClickedInventory() != e.getInventory()) return;

        int slot = e.getSlot();
        switch (type) {
            case MAIN_MENU -> handleMainMenu(p, slot);
            case GLOBAL_CONFIG -> handleGlobalConfig(p, slot, e.getClick());
            case FISH_CONFIG -> handleFishConfig(p, holder.getTargetId(), slot, e.getClick(), e.getCursor());
            case ZONE_CONFIG -> handleZoneConfig(p, holder.getTargetId(), holder.getPage(), slot);
            case ROD_CONFIG -> handleRodConfig(p, holder.getTargetId(), slot, e.getClick());
            case ROD_GRADE_CHANCES -> handleRodGradeChances(p, holder.getTargetId(), slot, e.getClick());
            case CODEX -> handleCodex(p, holder.getPage(), slot);
            case CONTEST_CONFIG -> handleContestConfig(p, slot, e.getClick());
            default -> {}
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (!(e.getPlayer() instanceof Player p)) return;
        if (!(e.getInventory().getHolder() instanceof GuiHolder holder)) return;

        if (holder.getType() == GuiType.TREASURE_ITEMS) {
            List<ItemStack> items = new ArrayList<>();
            for (ItemStack is : e.getInventory().getContents()) {
                if (is != null && !is.getType().isAir()) items.add(is.clone());
            }
            plugin.getConfigManager().setTreasureItems(items);
            p.sendMessage(ColorUtil.text("&e[낚시] &f보물 아이템 &e" + items.size() + "개&f가 저장되었습니다."));
        } else if (holder.getType() == GuiType.CONTEST_REWARD) {
            List<ItemStack> items = new ArrayList<>();
            for (ItemStack is : e.getInventory().getContents()) {
                if (is != null && !is.getType().isAir()) items.add(is.clone());
            }
            plugin.getContestManager().setRewards(holder.getTargetId(), items);
            p.sendMessage(ColorUtil.text("&6[낚시대회] &f보상 아이템 &e" + items.size() + "개&f가 저장되었습니다."));
        } else if (holder.getType() == GuiType.SHOP) {
            // 창을 닫을 때 안 팔고 남겨둔 아이템 반환
            for (int i = 0; i < 45; i++) {
                ItemStack is = e.getInventory().getItem(i);
                if (is != null && !is.getType().isAir()) {
                    e.getInventory().setItem(i, null);
                    Map<Integer, ItemStack> rem = p.getInventory().addItem(is);
                    rem.values().forEach(left -> p.getWorld().dropItemNaturally(p.getLocation(), left));
                }
            }
        }
    }

    private void handleMainMenu(Player p, int slot) {
        if (slot == 11) CodexGui.open(plugin, p, 0);
        else if (slot == 13) ShopGui.open(plugin, p);
        else if (slot == 15) {
            p.closeInventory();
            p.performCommand("낚시대회");
        }
    }

    private void handleGlobalConfig(Player p, int slot, ClickType click) {
        if (slot >= 10 && slot <= 16) {
            FishGrade grade = FishGrade.values()[slot - 10];
            double delta = ClickDelta.getDelta(click, 1.0, 10.0);
            if (delta != 0) {
                double next = plugin.getConfigManager().getGradeChance(grade) + delta;
                plugin.getConfigManager().setGradeChance(grade, next);
                p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.3f);
                GlobalConfigGui.open(plugin, p);
            }
        } else if (slot == 22) {
            GlobalConfigGui.openTreasureEditor(plugin, p);
        }
    }

    private void handleFishConfig(Player p, String fishId, int slot, ClickType click, ItemStack cursor) {
        FishData fish = plugin.getFishManager().getFish(fishId);
        if (fish == null) return;

        switch (slot) {
            case 10 -> {
                fish.setGrade(fish.getGrade().nextFishableGrade());
                plugin.getFishManager().save();
                p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.3f);
                FishConfigGui.open(plugin, p, fish);
            }
            case 11 -> {
                double d = ClickDelta.getDelta(click, 1.0, 10.0);
                if (d != 0) {
                    fish.setMinLength(fish.getMinLength() + d);
                    if (fish.getMaxLength() < fish.getMinLength()) fish.setMaxLength(fish.getMinLength());
                    plugin.getFishManager().save();
                    p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.3f);
                    FishConfigGui.open(plugin, p, fish);
                }
            }
            case 12 -> {
                double d = ClickDelta.getDelta(click, 1.0, 10.0);
                if (d != 0) {
                    fish.setMaxLength(fish.getMaxLength() + d);
                    plugin.getFishManager().save();
                    p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.3f);
                    FishConfigGui.open(plugin, p, fish);
                }
            }
            case 13 -> {
                double d = ClickDelta.getDelta(click, 100.0, 1000.0);
                if (d != 0) {
                    fish.setMinPrice(fish.getMinPrice() + d);
                    if (fish.getMaxPrice() < fish.getMinPrice()) fish.setMaxPrice(fish.getMinPrice());
                    plugin.getFishManager().save();
                    p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.3f);
                    FishConfigGui.open(plugin, p, fish);
                }
            }
            case 14 -> {
                double d = ClickDelta.getDelta(click, 100.0, 1000.0);
                if (d != 0) {
                    fish.setMaxPrice(fish.getMaxPrice() + d);
                    plugin.getFishManager().save();
                    p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.3f);
                    FishConfigGui.open(plugin, p, fish);
                }
            }
            case 15 -> {
                ItemStack source = (cursor != null && !cursor.getType().isAir()) ? cursor : p.getInventory().getItemInMainHand();
                if (source != null && !source.getType().isAir()) {
                    fish.setIcon(source);
                    plugin.getFishManager().save();
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8f, 1.2f);
                    FishConfigGui.open(plugin, p, fish);
                } else {
                    p.sendMessage(ColorUtil.text("&c[낚시] 변경할 아이템을 손이나 커서에 들고 클릭하세요."));
                }
            }
            case 16 -> {
                if (click == ClickType.SHIFT_RIGHT) {
                    plugin.getFishManager().deleteFish(fishId);
                    p.closeInventory();
                    p.sendMessage(ColorUtil.text("&c[낚시] &f물고기 '" + fishId + "' 이(가) 삭제되었습니다."));
                }
            }
        }
    }

    private void handleZoneConfig(Player p, String zoneName, int page, int slot) {
        FishingZone zone = plugin.getZoneManager().getZone(zoneName);
        if (zone == null) return;

        if (slot == 45 && page > 0) {
            ZoneConfigGui.open(plugin, p, zone, page - 1);
            return;
        }
        if (slot == 53) {
            ZoneConfigGui.open(plugin, p, zone, page + 1);
            return;
        }
        if (slot >= 0 && slot < 45) {
            List<FishData> allFish = new ArrayList<>(plugin.getFishManager().getAllFish());
            int idx = page * 45 + slot;
            if (idx < allFish.size()) {
                String fid = allFish.get(idx).getId();
                if (zone.getAllowedFish().contains(fid)) zone.getAllowedFish().remove(fid);
                else zone.getAllowedFish().add(fid);
                plugin.getZoneManager().save();
                p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.3f);
                ZoneConfigGui.open(plugin, p, zone, page);
            }
        }
    }

    private void handleRodConfig(Player p, String rodId, int slot, ClickType click) {
        RodData rod = plugin.getRodManager().getRod(rodId);
        if (rod == null) return;

        switch (slot) {
            case 10 -> {
                int d = ClickDelta.getIntDelta(click, 10, 100);
                if (d != 0) {
                    rod.setMaxDurability(rod.getMaxDurability() + d);
                    plugin.getRodManager().save();
                    p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.3f);
                    RodConfigGui.open(plugin, p, rod);
                }
            }
            case 11 -> {
                double d = ClickDelta.getDelta(click, 1.0, 10.0);
                if (d != 0) {
                    rod.setBaseSpeedBonus(rod.getBaseSpeedBonus() + d);
                    plugin.getRodManager().save();
                    p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.3f);
                    RodConfigGui.open(plugin, p, rod);
                }
            }
            case 12 -> {
                double d = ClickDelta.getDelta(click, 1.0, 10.0);
                if (d != 0) {
                    rod.setBaseLuckBonus(rod.getBaseLuckBonus() + d);
                    plugin.getRodManager().save();
                    p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.3f);
                    RodConfigGui.open(plugin, p, rod);
                }
            }
            case 13 -> {
                double d = ClickDelta.getDelta(click, 1.0, 10.0);
                if (d != 0) {
                    rod.setBaseDoubleChance(rod.getBaseDoubleChance() + d);
                    plugin.getRodManager().save();
                    p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.3f);
                    RodConfigGui.open(plugin, p, rod);
                }
            }
            case 14 -> {
                if (rod.getType() == RodType.BASIC) {
                    int d = ClickDelta.getIntDelta(click, 1, 5);
                    if (d != 0) {
                        rod.setMaxEnhances(rod.getMaxEnhances() + d);
                        plugin.getRodManager().save();
                        p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.3f);
                        RodConfigGui.open(plugin, p, rod);
                    }
                } else {
                    RodConfigGui.openGradeChances(plugin, p, rod);
                }
            }
            case 15 -> {
                p.getInventory().addItem(plugin.getRodManager().createRodItem(rod));
                p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8f, 1.2f);
                p.sendMessage(ColorUtil.text("&a[낚시대] &f'" + rod.getId() + "' 낚시대를 지급했습니다."));
            }
            case 16 -> {
                if (click == ClickType.SHIFT_RIGHT) {
                    plugin.getRodManager().deleteRod(rodId);
                    p.closeInventory();
                    p.sendMessage(ColorUtil.text("&c[낚시대] &f'" + rodId + "' 낚시대 설정을 삭제했습니다."));
                }
            }
        }
    }

    private void handleRodGradeChances(Player p, String rodId, int slot, ClickType click) {
        RodData rod = plugin.getRodManager().getRod(rodId);
        if (rod == null) return;
        if (slot == 22) {
            RodConfigGui.open(plugin, p, rod);
            return;
        }
        if (slot >= 10 && slot <= 16) {
            FishGrade grade = FishGrade.values()[slot - 10];
            double d = ClickDelta.getDelta(click, 1.0, 10.0);
            if (d != 0) {
                double next = Math.max(0.0, rod.getGradeChances().getOrDefault(grade, 0.0) + d);
                rod.getGradeChances().put(grade, Math.round(next * 10.0) / 10.0);
                plugin.getRodManager().save();
                p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.3f);
                RodConfigGui.openGradeChances(plugin, p, rod);
            }
        }
    }

    private void handleCodex(Player p, int page, int slot) {
        if (slot == 45 && page > 0) CodexGui.open(plugin, p, page - 1);
        else if (slot == 53) CodexGui.open(plugin, p, page + 1);
    }

    private void handleContestConfig(Player p, int slot, ClickType click) {
        ContestManager cm = plugin.getContestManager();
        switch (slot) {
            case 10 -> {
                int d = ClickDelta.getIntDelta(click, 1, 10);
                if (d != 0) {
                    cm.setDurationMinutes(cm.getDurationMinutes() + d);
                    p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.3f);
                    ContestConfigGui.open(plugin, p);
                }
            }
            case 11 -> {
                cm.setCriteria(cm.getCriteria().next());
                p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.3f);
                ContestConfigGui.open(plugin, p);
            }
            case 12 -> ContestConfigGui.openRewardEditor(plugin, p, "1", "1위");
            case 13 -> ContestConfigGui.openRewardEditor(plugin, p, "2", "2위");
            case 14 -> ContestConfigGui.openRewardEditor(plugin, p, "3", "3위");
            case 15 -> ContestConfigGui.openRewardEditor(plugin, p, "participation", "참가상");
            case 16 -> {
                if (cm.isActive()) cm.endContest();
                else cm.startContest();
                ContestConfigGui.open(plugin, p);
            }
        }
    }

    private void sellShopSlotItems(Player p, Inventory shopInv) {
        double totalMoney = 0;
        int totalCount = 0;
        for (int i = 0; i < 45; i++) {
            ItemStack item = shopInv.getItem(i);
            if (plugin.getFishManager().isCaughtFish(item)) {
                totalMoney += plugin.getFishManager().getFishPrice(item) * item.getAmount();
                totalCount += item.getAmount();
                shopInv.setItem(i, null);
            }
        }
        payPlayer(p, totalMoney, totalCount);
    }

    private void sellAllFish(Player p, Inventory shopInv) {
        double totalMoney = 0;
        int totalCount = 0;
        for (int i = 0; i < 45; i++) {
            ItemStack item = shopInv.getItem(i);
            if (plugin.getFishManager().isCaughtFish(item)) {
                totalMoney += plugin.getFishManager().getFishPrice(item) * item.getAmount();
                totalCount += item.getAmount();
                shopInv.setItem(i, null);
            }
        }
        for (int i = 0; i < p.getInventory().getSize(); i++) {
            ItemStack item = p.getInventory().getItem(i);
            if (plugin.getFishManager().isCaughtFish(item)) {
                totalMoney += plugin.getFishManager().getFishPrice(item) * item.getAmount();
                totalCount += item.getAmount();
                p.getInventory().setItem(i, null);
            }
        }
        payPlayer(p, totalMoney, totalCount);
    }

    private void payPlayer(Player p, double amount, int count) {
        if (count == 0) {
            p.sendMessage(ColorUtil.text("&c[상점] &f판매할 물고기가 없습니다."));
            return;
        }
        Economy eco = plugin.getEconomy();
        if (eco != null) {
            eco.depositPlayer(p, amount);
            p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.3f);
            p.sendMessage(ColorUtil.text("&6[상점] &f물고기 &e" + count + "마리&f를 판매하여 &a" + String.format("%,.0f원", amount) + "&f을 획득했습니다!"));
        } else {
            p.sendMessage(ColorUtil.text("&c[상점] &fVault 경제 플러그인이 연동되지 않아 금액을 지급할 수 없습니다."));
        }
    }
}
