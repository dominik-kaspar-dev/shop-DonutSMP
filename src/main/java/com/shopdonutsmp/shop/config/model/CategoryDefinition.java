package com.shopdonutsmp.shop.config.model;

import java.util.Collections;
import java.util.List;
import org.bukkit.Material;

public final class CategoryDefinition {

    private final String slug;
    private final Material material;
    private final String name;
    private final List<String> lore;
    private final int slot;

    public CategoryDefinition(String slug, Material material, String name, List<String> lore, int slot) {
        this.slug = slug;
        this.material = material;
        this.name = name;
        this.lore = lore == null ? Collections.emptyList() : Collections.unmodifiableList(lore);
        this.slot = slot;
    }

    public String getSlug() {
        return slug;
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

    public int getSlot() {
        return slot;
    }
}
