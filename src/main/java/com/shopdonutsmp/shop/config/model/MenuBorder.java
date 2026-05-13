package com.shopdonutsmp.shop.config.model;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.bukkit.Material;

public final class MenuBorder {

    private final Material material;
    private final String name;
    private final List<String> lore;
    private final Set<Integer> slots;
    private final boolean fillEmpty;

    public MenuBorder(Material material, String name, List<String> lore, Set<Integer> slots, boolean fillEmpty) {
        this.material = material;
        this.name = name;
        this.lore = lore == null ? Collections.emptyList() : Collections.unmodifiableList(lore);
        this.slots = Collections.unmodifiableSet(slots);
        this.fillEmpty = fillEmpty;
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

    public Set<Integer> getSlots() {
        return slots;
    }

    public boolean isFillEmpty() {
        return fillEmpty;
    }
}
