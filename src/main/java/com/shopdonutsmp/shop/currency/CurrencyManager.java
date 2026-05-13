package com.shopdonutsmp.shop.currency;

import com.shopdonutsmp.shop.ShopDonutSMP;
import com.shopdonutsmp.shop.util.TextUtil;
import java.util.EnumMap;
import java.util.Map;
import net.milkbowl.vault.economy.Economy;
import org.black_ixx.playerpoints.PlayerPoints;
import org.black_ixx.playerpoints.PlayerPointsAPI;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;

public class CurrencyManager {

    private final ShopDonutSMP plugin;
    private final Map<CurrencyType, CurrencyProvider> providers = new EnumMap<>(CurrencyType.class);

    public CurrencyManager(ShopDonutSMP plugin) {
        this.plugin = plugin;
    }

    public void initialize() {
        providers.clear();

        // To add a new currency: add a new enum entry, implement CurrencyProvider,
        // then register it here when the dependency is available.
        setupVault();
        setupPlayerPoints();
    }

    public void reload() {
        initialize();
    }

    public boolean isAvailable(CurrencyType type) {
        CurrencyProvider provider = providers.get(type);
        return provider != null && provider.isAvailable();
    }

    public CurrencyProvider getProvider(CurrencyType type) {
        return providers.get(type);
    }

    public String format(CurrencyType type, double amount) {
        CurrencyProvider provider = providers.get(type);
        if (provider != null) {
            return provider.format(amount);
        }
        return TextUtil.formatAmount(amount);
    }

    private void setupVault() {
        RegisteredServiceProvider<Economy> registration = Bukkit.getServicesManager().getRegistration(Economy.class);
        if (registration != null && registration.getProvider() != null) {
            providers.put(CurrencyType.VAULT, new VaultCurrencyProvider(registration.getProvider()));
        } else {
            plugin.getLogger().info("Vault economy not found. VAULT currency disabled.");
        }
    }

    private void setupPlayerPoints() {
        if (Bukkit.getPluginManager().getPlugin("PlayerPoints") == null) {
            plugin.getLogger().info("PlayerPoints not found. PLAYERPOINTS currency disabled.");
            return;
        }

        PlayerPointsAPI api = PlayerPoints.getInstance().getAPI();
        if (api != null) {
            providers.put(CurrencyType.PLAYERPOINTS, new PlayerPointsCurrencyProvider(api));
        } else {
            plugin.getLogger().info("PlayerPoints API not available. PLAYERPOINTS currency disabled.");
        }
    }
}
