package com.shopdonutsmp.shop.currency;

import java.util.UUID;

public interface CurrencyProvider {

    boolean isAvailable();

    double getBalance(UUID playerId);

    boolean has(UUID playerId, double amount);

    boolean withdraw(UUID playerId, double amount);

    String format(double amount);
}
