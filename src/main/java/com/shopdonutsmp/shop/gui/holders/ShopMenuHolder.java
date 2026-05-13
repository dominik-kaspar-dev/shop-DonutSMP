package com.shopdonutsmp.shop.gui.holders;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class ShopMenuHolder implements InventoryHolder {

    private final String shopSlug;

    public ShopMenuHolder(String shopSlug) {
        this.shopSlug = shopSlug;
    }

    public String getShopSlug() {
        return shopSlug;
    }

    @Override
    public Inventory getInventory() {
        return null;
    }
}
