package com.shopdonutsmp.shop.currency;

import java.util.UUID;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;

public class VaultCurrencyProvider implements CurrencyProvider {

    private final Economy economy;

    public VaultCurrencyProvider(Economy economy) {
        this.economy = economy;
    }

    @Override
    public boolean isAvailable() {
        return economy != null;
    }

    @Override
    public double getBalance(UUID playerId) {
        return economy.getBalance(Bukkit.getOfflinePlayer(playerId));
    }

    @Override
    public boolean has(UUID playerId, double amount) {
        return economy.has(Bukkit.getOfflinePlayer(playerId), amount);
    }

    @Override
    public boolean withdraw(UUID playerId, double amount) {
        EconomyResponse response = economy.withdrawPlayer(Bukkit.getOfflinePlayer(playerId), amount);
        return response != null && response.transactionSuccess();
    }

    @Override
    public String format(double amount) {
        return economy.format(amount);
    }
}
