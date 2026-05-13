package com.shopdonutsmp.shop.currency;

import java.util.UUID;
import org.black_ixx.playerpoints.PlayerPointsAPI;

public class PlayerPointsCurrencyProvider implements CurrencyProvider {

    private final PlayerPointsAPI api;

    public PlayerPointsCurrencyProvider(PlayerPointsAPI api) {
        this.api = api;
    }

    @Override
    public boolean isAvailable() {
        return api != null;
    }

    @Override
    public double getBalance(UUID playerId) {
        return api.look(playerId);
    }

    @Override
    public boolean has(UUID playerId, double amount) {
        return api.look(playerId) >= toPoints(amount);
    }

    @Override
    public boolean withdraw(UUID playerId, double amount) {
        return api.take(playerId, toPoints(amount));
    }

    @Override
    public String format(double amount) {
        return toPoints(amount) + " Points";
    }

    private int toPoints(double amount) {
        return (int) Math.round(amount);
    }
}
