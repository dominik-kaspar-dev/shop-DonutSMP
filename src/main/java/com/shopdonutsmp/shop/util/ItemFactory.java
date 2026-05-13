package com.shopdonutsmp.shop.util;

import com.shopdonutsmp.shop.config.model.CategoryDefinition;
import com.shopdonutsmp.shop.config.model.MenuBorder;
import com.shopdonutsmp.shop.config.model.ShopItem;
import com.shopdonutsmp.shop.currency.CurrencyManager;
import com.shopdonutsmp.shop.gui.QuantityMenuConfig;
import com.shopdonutsmp.shop.gui.QuantitySession;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class ItemFactory {

    private ItemFactory() {
    }

    public static ItemStack createBorderItem(MenuBorder border) {
        ItemStack item = new ItemStack(border.getMaterial());
        applyMeta(item, border.getName(), border.getLore());
        return item;
    }

    public static ItemStack createCategoryItem(CategoryDefinition category) {
        ItemStack item = new ItemStack(category.getMaterial());
        applyMeta(item, category.getName(), category.getLore());
        return item;
    }

    public static ItemStack createPurchaseItem(ShopItem item) {
        ItemStack stack = new ItemStack(item.getMaterial());
        applyMeta(stack, item.getName(), item.getLore());
        return stack;
    }

    public static ItemStack createShopDisplayItem(ShopItem item, CurrencyManager currencyManager) {
        ItemStack stack = createPurchaseItem(item);
        List<String> lore = new ArrayList<>(item.getLore());
        if (!lore.isEmpty()) {
            lore.add(" ");
        }

        String formattedPrice = currencyManager.format(item.getCurrencyType(), item.getPrice());
        lore.add("&7Price: &f" + formattedPrice);
        lore.add("&7Currency: &f" + item.getCurrencyType().getDisplayName());

        if (!currencyManager.isAvailable(item.getCurrencyType())) {
            lore.add("&cUnavailable");
        }

        applyMeta(stack, item.getName(), lore);
        return stack;
    }

    public static ItemStack createQuantityDisplayItem(QuantitySession session, QuantityMenuConfig config,
                                                      CurrencyManager currencyManager) {
        ShopItem item = session.getItem();
        ItemStack stack = createPurchaseItem(item);
        int displayAmount = Math.max(1, Math.min(session.getAmount(), stack.getMaxStackSize()));
        stack.setAmount(displayAmount);

        List<String> lore = new ArrayList<>(item.getLore());
        if (!config.getDisplayLore().isEmpty()) {
            Map<String, String> placeholders = new HashMap<>();
            String unitPrice = currencyManager.format(item.getCurrencyType(), item.getPrice());
            String total = currencyManager.format(item.getCurrencyType(), item.getPrice() * session.getAmount());
            placeholders.put("price", unitPrice);
            placeholders.put("total", total);
            placeholders.put("currency", item.getCurrencyType().getDisplayName());
            placeholders.put("amount", String.valueOf(session.getAmount()));

            for (String line : config.getDisplayLore()) {
                lore.add(TextUtil.applyPlaceholders(line, placeholders));
            }
        }

        applyMeta(stack, item.getName(), lore);
        return stack;
    }

    public static ItemStack createButtonItem(Material material, String name, List<String> lore) {
        ItemStack stack = new ItemStack(material);
        applyMeta(stack, name, lore);
        return stack;
    }

    private static void applyMeta(ItemStack item, String name, List<String> lore) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }
        if (name != null && !name.isEmpty()) {
            meta.setDisplayName(TextUtil.colorize(name));
        }
        if (lore != null && !lore.isEmpty()) {
            meta.setLore(TextUtil.colorize(lore));
        }
        item.setItemMeta(meta);
    }
}
