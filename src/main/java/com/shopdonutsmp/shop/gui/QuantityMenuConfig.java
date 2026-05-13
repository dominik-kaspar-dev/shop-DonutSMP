package com.shopdonutsmp.shop.gui;

import com.shopdonutsmp.shop.config.model.MenuBorder;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.bukkit.inventory.ItemStack;

public class QuantityMenuConfig {

    private final String title;
    private final int size;
    private final MenuBorder border;
    private final int minAmount;
    private final int maxAmount;
    private final int displaySlot;
    private final List<String> displayLore;
    private final int confirmSlot;
    private final ItemStack confirmItem;
    private final int cancelSlot;
    private final ItemStack cancelItem;
    private final Map<Integer, Integer> deltaBySlot;
    private final Map<Integer, ItemStack> changeButtons;

    public QuantityMenuConfig(String title, int size, MenuBorder border, int minAmount, int maxAmount,
                              int displaySlot, List<String> displayLore, int confirmSlot, ItemStack confirmItem,
                              int cancelSlot, ItemStack cancelItem, Map<Integer, Integer> deltaBySlot,
                              Map<Integer, ItemStack> changeButtons) {
        this.title = title;
        this.size = size;
        this.border = border;
        this.minAmount = minAmount;
        this.maxAmount = maxAmount;
        this.displaySlot = displaySlot;
        this.displayLore = displayLore == null ? Collections.emptyList() : Collections.unmodifiableList(displayLore);
        this.confirmSlot = confirmSlot;
        this.confirmItem = confirmItem;
        this.cancelSlot = cancelSlot;
        this.cancelItem = cancelItem;
        this.deltaBySlot = Collections.unmodifiableMap(deltaBySlot);
        this.changeButtons = Collections.unmodifiableMap(changeButtons);
    }

    public String getTitle() {
        return title;
    }

    public int getSize() {
        return size;
    }

    public MenuBorder getBorder() {
        return border;
    }

    public int getMinAmount() {
        return minAmount;
    }

    public int getMaxAmount() {
        return maxAmount;
    }

    public int getDisplaySlot() {
        return displaySlot;
    }

    public List<String> getDisplayLore() {
        return displayLore;
    }

    public int getConfirmSlot() {
        return confirmSlot;
    }

    public ItemStack getConfirmItem() {
        return confirmItem;
    }

    public int getCancelSlot() {
        return cancelSlot;
    }

    public ItemStack getCancelItem() {
        return cancelItem;
    }

    public Map<Integer, ItemStack> getChangeButtons() {
        return changeButtons;
    }

    public Integer getDelta(int slot) {
        return deltaBySlot.get(slot);
    }

    public boolean isConfirmSlot(int slot) {
        return slot == confirmSlot;
    }

    public boolean isCancelSlot(int slot) {
        return slot == cancelSlot;
    }
}
