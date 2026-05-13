package com.shopdonutsmp.shop.config.model;

import com.shopdonutsmp.shop.currency.CurrencyType;
import java.util.Collections;
import java.util.List;
import org.bukkit.Material;

public final class ShopItem {

    private final String key;
    private final Material material;
    private final String name;
    private final List<String> lore;
    private final double price;
    private final CurrencyType currencyType;
    private final int slot;

    public ShopItem(String key, Material material, String name, List<String> lore, double price, CurrencyType currencyType, int slot) {
        this.key = key;
        this.material = material;
        this.name = name;
        this.lore = lore == null ? Collections.emptyList() : Collections.unmodifiableList(lore);
        this.price = price;
        this.currencyType = currencyType;
        this.slot = slot;
    }

    public String getKey() {
        return key;
    }

    public Material getMaterial() {
        return material;
    }

    public String getName() {
        return name;
    }

    public List<String> getLore() {
        return lore;
    }

    public double getPrice() {
        return price;
    }

    public CurrencyType getCurrencyType() {
        return currencyType;
    }

    public int getSlot() {
        return slot;
    }
}
