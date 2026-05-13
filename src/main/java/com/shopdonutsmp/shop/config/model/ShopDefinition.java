package com.shopdonutsmp.shop.config.model;

import java.util.Collections;
import java.util.Map;

public final class ShopDefinition {

    private final String slug;
    private final MenuConfig menuConfig;
    private final Map<Integer, ShopItem> itemsBySlot;

    public ShopDefinition(String slug, MenuConfig menuConfig, Map<Integer, ShopItem> itemsBySlot) {
        this.slug = slug;
        this.menuConfig = menuConfig;
        this.itemsBySlot = Collections.unmodifiableMap(itemsBySlot);
    }

    public String getSlug() {
        return slug;
    }

    public MenuConfig getMenuConfig() {
        return menuConfig;
    }

    public Map<Integer, ShopItem> getItemsBySlot() {
        return itemsBySlot;
    }

    public ShopItem getItemBySlot(int slot) {
        return itemsBySlot.get(slot);
    }
}
