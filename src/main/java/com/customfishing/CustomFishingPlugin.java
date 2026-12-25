package com.customfishing;

import com.customfishing.command.ContestCommand;
import com.customfishing.command.FishingCommand;
import com.customfishing.command.RodCommand;
import com.customfishing.listener.*;
import com.customfishing.manager.*;
import com.customfishing.util.PdcKeys;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class CustomFishingPlugin extends JavaPlugin {
    private PdcKeys pdcKeys;
    private ConfigManager configManager;
    private FishManager fishManager;
    private ZoneManager zoneManager;
    private RodManager rodManager;
    private CodexManager codexManager;
    private ContestManager contestManager;
    private Economy economy;

    @Override
    public void onEnable() {
        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }

        this.pdcKeys = new PdcKeys(this);
        this.configManager = new ConfigManager(this);
        this.fishManager = new FishManager(this);
        this.zoneManager = new ZoneManager(this);
        this.rodManager = new RodManager(this);
        this.codexManager = new CodexManager(this);
        this.contestManager = new ContestManager(this);

        setupEconomy();
        registerCommands();
        registerListeners();

        getLogger().info("CustomFishingPlugin이 정상적으로 활성화되었습니다!");
    }

    @Override
    public void onDisable() {
        if (configManager != null) configManager.save();
        if (fishManager != null) fishManager.save();
        if (zoneManager != null) zoneManager.save();
        if (rodManager != null) rodManager.save();
        if (codexManager != null) codexManager.save();
        if (contestManager != null) contestManager.save();
    }

    private void setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            getLogger().warning("Vault 플러그인이 감지되지 않았습니다. 물고기 판매 상점 지급이 비활성화됩니다.");
            return;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp != null) {
            economy = rsp.getProvider();
            getLogger().info("Vault 경제 플러그인 연동 완료: " + economy.getName());
        }
    }

    private void registerCommands() {
        FishingCommand fishCmd = new FishingCommand(this);
        PluginCommand c1 = getCommand("낚시");
        if (c1 != null) { c1.setExecutor(fishCmd); c1.setTabCompleter(fishCmd); }

        RodCommand rodCmd = new RodCommand(this);
        PluginCommand c2 = getCommand("낚시대");
        if (c2 != null) { c2.setExecutor(rodCmd); c2.setTabCompleter(rodCmd); }

        ContestCommand contestCmd = new ContestCommand(this);
        PluginCommand c3 = getCommand("낚시대회");
        if (c3 != null) { c3.setExecutor(contestCmd); c3.setTabCompleter(contestCmd); }
    }

    private void registerListeners() {
        var pm = getServer().getPluginManager();
        pm.registerEvents(new FishingListener(this), this);
        pm.registerEvents(new ZoneToolListener(this), this);
        pm.registerEvents(new RodEnhanceListener(this), this);
        pm.registerEvents(new GuiListener(this), this);
        pm.registerEvents(new PlayerJoinListener(this), this);
    }

    public PdcKeys getPdcKeys() { return pdcKeys; }
    public ConfigManager getConfigManager() { return configManager; }
    public FishManager getFishManager() { return fishManager; }
    public ZoneManager getZoneManager() { return zoneManager; }
    public RodManager getRodManager() { return rodManager; }
    public CodexManager getCodexManager() { return codexManager; }
    public ContestManager getContestManager() { return contestManager; }
    public Economy getEconomy() { return economy; }
}
