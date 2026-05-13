package com.shopdonutsmp.shop.gui;

import com.shopdonutsmp.shop.config.model.ShopItem;

public class QuantitySession {

    private final String shopSlug;
    private final ShopItem item;
    private int amount;

    public QuantitySession(String shopSlug, ShopItem item, int amount) {
        this.shopSlug = shopSlug;
        this.item = item;
        this.amount = amount;
    }

    public String getShopSlug() {
        return shopSlug;
    }

    public ShopItem getItem() {
        return item;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }
}
