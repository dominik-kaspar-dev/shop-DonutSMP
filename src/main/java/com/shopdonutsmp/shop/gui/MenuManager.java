package com.shopdonutsmp.shop.gui;

import com.shopdonutsmp.shop.ShopDonutSMP;
import com.shopdonutsmp.shop.config.ConfigManager;
import com.shopdonutsmp.shop.config.model.CategoryDefinition;
import com.shopdonutsmp.shop.config.model.MenuBorder;
import com.shopdonutsmp.shop.config.model.MenuConfig;
import com.shopdonutsmp.shop.config.model.ShopDefinition;
import com.shopdonutsmp.shop.config.model.ShopItem;
import com.shopdonutsmp.shop.currency.CurrencyManager;
import com.shopdonutsmp.shop.currency.CurrencyProvider;
import com.shopdonutsmp.shop.currency.CurrencyType;
import com.shopdonutsmp.shop.gui.holders.MainMenuHolder;
import com.shopdonutsmp.shop.gui.holders.QuantityMenuHolder;
import com.shopdonutsmp.shop.gui.holders.ShopMenuHolder;
import com.shopdonutsmp.shop.util.InventoryUtil;
import com.shopdonutsmp.shop.util.ItemFactory;
import com.shopdonutsmp.shop.util.TextUtil;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class MenuManager {

    private final ShopDonutSMP plugin;
    private final ConfigManager configManager;
    private final CurrencyManager currencyManager;
    private final Map<String, Inventory> shopMenus = new HashMap<>();
    private final Map<UUID, QuantitySession> quantitySessions = new HashMap<>();
    private Inventory mainMenu;

    public MenuManager(ShopDonutSMP plugin, ConfigManager configManager, CurrencyManager currencyManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.currencyManager = currencyManager;
    }

    public void buildMenus() {
        this.mainMenu = buildMainMenu();
        shopMenus.clear();
        for (ShopDefinition shop : configManager.getShops().values()) {
            shopMenus.put(shop.getSlug(), buildShopMenu(shop));
        }
    }

    public void reload() {
        quantitySessions.clear();
        buildMenus();
    }

    public void openMainMenu(Player player) {
        if (mainMenu != null) {
            player.openInventory(mainMenu);
        }
    }

    public void openShopMenu(Player player, String shopSlug) {
        Inventory inventory = shopMenus.get(shopSlug);
        if (inventory == null) {
            sendMessage(player, "shop-not-found", null);
            return;
        }
        player.openInventory(inventory);
    }

    public void handleMainMenuClick(Player player, int slot) {
        CategoryDefinition category = configManager.getCategoryBySlot(slot);
        if (category == null) {
            return;
        }
        openShopMenu(player, category.getSlug());
    }

    public void handleShopMenuClick(Player player, String shopSlug, int slot) {
        ShopDefinition shop = configManager.getShop(shopSlug);
        if (shop == null) {
            sendMessage(player, "shop-not-found", null);
            return;
        }

        ShopItem item = shop.getItemBySlot(slot);
        if (item == null) {
            return;
        }

        openQuantityMenu(player, shopSlug, item);
    }

    public void handleQuantityMenuClick(Player player, int slot) {
        QuantitySession session = quantitySessions.get(player.getUniqueId());
        if (session == null) {
            return;
        }

        QuantityMenuConfig menuConfig = configManager.getQuantityMenuConfig();
        if (menuConfig.isConfirmSlot(slot)) {
            attemptPurchase(player, session);
            return;
        }

        if (menuConfig.isCancelSlot(slot)) {
            quantitySessions.remove(player.getUniqueId());
            openShopMenu(player, session.getShopSlug());
            return;
        }

        Integer delta = menuConfig.getDelta(slot);
        if (delta != null) {
            int newAmount = session.getAmount() + delta;
            newAmount = Math.max(menuConfig.getMinAmount(), Math.min(menuConfig.getMaxAmount(), newAmount));
            session.setAmount(newAmount);
            updateQuantityDisplay(player.getOpenInventory().getTopInventory(), session);
        }
    }

    public void clearSession(UUID playerId) {
        quantitySessions.remove(playerId);
    }

    private Inventory buildMainMenu() {
        MenuConfig menuConfig = configManager.getMainMenuConfig();
        Inventory inventory = Bukkit.createInventory(new MainMenuHolder(), menuConfig.getSize(),
                TextUtil.colorize(menuConfig.getTitle()));

        applyBorder(inventory, menuConfig.getBorder());
        for (CategoryDefinition category : configManager.getCategories().values()) {
            inventory.setItem(category.getSlot(), ItemFactory.createCategoryItem(category));
        }

        fillEmpty(inventory, menuConfig.getBorder());
        return inventory;
    }

    private Inventory buildShopMenu(ShopDefinition shop) {
        MenuConfig menuConfig = shop.getMenuConfig();
        Inventory inventory = Bukkit.createInventory(new ShopMenuHolder(shop.getSlug()), menuConfig.getSize(),
                TextUtil.colorize(menuConfig.getTitle()));

        applyBorder(inventory, menuConfig.getBorder());
        for (ShopItem item : shop.getItemsBySlot().values()) {
            inventory.setItem(item.getSlot(), ItemFactory.createShopDisplayItem(item, currencyManager));
        }

        fillEmpty(inventory, menuConfig.getBorder());
        return inventory;
    }

    private void openQuantityMenu(Player player, String shopSlug, ShopItem item) {
        QuantityMenuConfig menuConfig = configManager.getQuantityMenuConfig();
        Inventory inventory = Bukkit.createInventory(new QuantityMenuHolder(), menuConfig.getSize(),
                TextUtil.colorize(menuConfig.getTitle()));

        applyBorder(inventory, menuConfig.getBorder());

        for (Map.Entry<Integer, ItemStack> entry : menuConfig.getChangeButtons().entrySet()) {
            inventory.setItem(entry.getKey(), entry.getValue().clone());
        }

        inventory.setItem(menuConfig.getConfirmSlot(), menuConfig.getConfirmItem().clone());
        inventory.setItem(menuConfig.getCancelSlot(), menuConfig.getCancelItem().clone());

        QuantitySession session = new QuantitySession(shopSlug, item, menuConfig.getMinAmount());
        quantitySessions.put(player.getUniqueId(), session);
        updateQuantityDisplay(inventory, session);

        fillEmpty(inventory, menuConfig.getBorder());
        player.openInventory(inventory);
    }

    private void updateQuantityDisplay(Inventory inventory, QuantitySession session) {
        QuantityMenuConfig menuConfig = configManager.getQuantityMenuConfig();
        ItemStack display = ItemFactory.createQuantityDisplayItem(session, menuConfig, currencyManager);
        inventory.setItem(menuConfig.getDisplaySlot(), display);
    }

    private void attemptPurchase(Player player, QuantitySession session) {
        QuantityMenuConfig menuConfig = configManager.getQuantityMenuConfig();
        int amount = session.getAmount();
        if (amount < menuConfig.getMinAmount()) {
            sendMessage(player, "invalid-amount", null);
            return;
        }

        ShopItem item = session.getItem();
        CurrencyType currencyType = item.getCurrencyType();
        if (!currencyManager.isAvailable(currencyType)) {
            sendMessage(player, "currency-unavailable", null);
            return;
        }

        double totalPrice = item.getPrice() * amount;
        CurrencyProvider provider = currencyManager.getProvider(currencyType);
        if (provider == null || !provider.has(player.getUniqueId(), totalPrice)) {
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("amount", currencyManager.format(currencyType, totalPrice));
            placeholders.put("currency", currencyType.getDisplayName());
            sendMessage(player, "not-enough-funds", placeholders);
            return;
        }

        ItemStack purchaseItem = ItemFactory.createPurchaseItem(item);
        if (!InventoryUtil.canFit(player.getInventory(), purchaseItem, amount)) {
            sendMessage(player, "not-enough-space", null);
            return;
        }

        if (!provider.withdraw(player.getUniqueId(), totalPrice)) {
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("amount", currencyManager.format(currencyType, totalPrice));
            placeholders.put("currency", currencyType.getDisplayName());
            sendMessage(player, "not-enough-funds", placeholders);
            return;
        }

        InventoryUtil.giveItems(player.getInventory(), purchaseItem, amount);

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("amount", String.valueOf(amount));
        placeholders.put("item", item.getName());
        placeholders.put("price", currencyManager.format(currencyType, totalPrice));
        placeholders.put("currency", currencyType.getDisplayName());
        sendMessage(player, "purchase-success", placeholders);

        quantitySessions.remove(player.getUniqueId());
        if (configManager.isCloseOnPurchase()) {
            player.closeInventory();
        } else {
            openShopMenu(player, session.getShopSlug());
        }
    }

    private void applyBorder(Inventory inventory, MenuBorder border) {
        if (border == null) {
            return;
        }

        ItemStack borderItem = ItemFactory.createBorderItem(border);
        for (int slot : border.getSlots()) {
            if (slot >= 0 && slot < inventory.getSize()) {
                inventory.setItem(slot, borderItem.clone());
            }
        }
    }

    private void fillEmpty(Inventory inventory, MenuBorder border) {
        if (border == null || !border.isFillEmpty()) {
            return;
        }

        ItemStack borderItem = ItemFactory.createBorderItem(border);
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            if (inventory.getItem(slot) == null) {
                inventory.setItem(slot, borderItem.clone());
            }
        }
    }

    private void sendMessage(Player player, String key, Map<String, String> placeholders) {
        String message = configManager.getMessage(key);
        if (message == null || message.isEmpty()) {
            return;
        }
        String parsed = TextUtil.applyPlaceholders(message, placeholders);
        player.sendMessage(TextUtil.colorize(parsed));
    }
}
