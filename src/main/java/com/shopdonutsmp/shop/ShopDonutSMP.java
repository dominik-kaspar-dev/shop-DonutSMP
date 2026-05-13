package com.shopdonutsmp.shop;

import com.shopdonutsmp.shop.commands.ShopCommand;
import com.shopdonutsmp.shop.config.ConfigManager;
import com.shopdonutsmp.shop.currency.CurrencyManager;
import com.shopdonutsmp.shop.gui.MenuManager;
import com.shopdonutsmp.shop.listeners.MenuListener;
import org.bstats.bukkit.Metrics;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class ShopDonutSMP extends JavaPlugin {

    private ConfigManager configManager;
    private CurrencyManager currencyManager;
    private MenuManager menuManager;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.configManager.load();

        this.currencyManager = new CurrencyManager(this);
        this.currencyManager.initialize();

        this.menuManager = new MenuManager(this, configManager, currencyManager);
        this.menuManager.buildMenus();

        Bukkit.getPluginManager().registerEvents(new MenuListener(menuManager), this);

        ShopCommand shopCommand = new ShopCommand(this, menuManager, configManager);
        if (getCommand("shop") != null) {
            getCommand("shop").setExecutor(shopCommand);
            getCommand("shop").setTabCompleter(shopCommand);
        }

        new Metrics(this, 31295);
    }

    public void reloadPlugin() {
        configManager.reload();
        currencyManager.reload();
        menuManager.reload();
    }
}
