package com.shopdonutsmp.shop.util;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public final class InventoryUtil {

    private InventoryUtil() {
    }

    public static boolean canFit(Inventory inventory, ItemStack item, int amount) {
        if (amount <= 0) {
            return true;
        }

        int space = 0;
        int maxStack = item.getMaxStackSize();
        ItemStack[] contents = inventory.getStorageContents();
        for (ItemStack content : contents) {
            if (content == null || content.getType().isAir()) {
                space += maxStack;
            } else if (content.isSimilar(item)) {
                space += Math.max(0, maxStack - content.getAmount());
            }

            if (space >= amount) {
                return true;
            }
        }
        return space >= amount;
    }

    public static void giveItems(Inventory inventory, ItemStack item, int amount) {
        int remaining = amount;
        int maxStack = item.getMaxStackSize();
        while (remaining > 0) {
            int give = Math.min(maxStack, remaining);
            ItemStack stack = item.clone();
            stack.setAmount(give);
            inventory.addItem(stack);
            remaining -= give;
        }
    }
}
