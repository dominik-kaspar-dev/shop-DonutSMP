package com.shopdonutsmp.shop.config;

import com.shopdonutsmp.shop.ShopDonutSMP;
import com.shopdonutsmp.shop.config.model.CategoryDefinition;
import com.shopdonutsmp.shop.config.model.MenuBorder;
import com.shopdonutsmp.shop.config.model.MenuConfig;
import com.shopdonutsmp.shop.config.model.ShopDefinition;
import com.shopdonutsmp.shop.config.model.ShopItem;
import com.shopdonutsmp.shop.currency.CurrencyType;
import com.shopdonutsmp.shop.gui.QuantityMenuConfig;
import com.shopdonutsmp.shop.util.ItemFactory;
import com.shopdonutsmp.shop.util.MenuLayoutUtil;
import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

public class ConfigManager {

    private final ShopDonutSMP plugin;
    private FileConfiguration mainConfig;
    private MenuConfig mainMenuConfig;
    private Map<String, CategoryDefinition> categories = new LinkedHashMap<>();
    private Map<Integer, CategoryDefinition> categoriesBySlot = new HashMap<>();
    private Map<String, ShopDefinition> shops = new LinkedHashMap<>();
    private QuantityMenuConfig quantityMenuConfig;

    public ConfigManager(ShopDonutSMP plugin) {
        this.plugin = plugin;
    }

    public void load() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }

        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        this.mainConfig = plugin.getConfig();

        ensureDefaults();

        YamlConfiguration categoriesConfig = YamlConfiguration.loadConfiguration(getCategoriesFile());
        this.mainMenuConfig = parseMenuConfig(categoriesConfig, "gui", 27, "&8Categories");
        this.categories = loadCategories(categoriesConfig);
        this.categoriesBySlot = buildCategorySlotMap(categories);

        this.shops = loadShops();
        this.quantityMenuConfig = loadQuantityMenuConfig();
    }

    public void reload() {
        load();
    }

    public MenuConfig getMainMenuConfig() {
        return mainMenuConfig;
    }

    public Map<String, CategoryDefinition> getCategories() {
        return categories;
    }

    public CategoryDefinition getCategoryBySlot(int slot) {
        return categoriesBySlot.get(slot);
    }

    public Map<String, ShopDefinition> getShops() {
        return shops;
    }

    public ShopDefinition getShop(String slug) {
        return shops.get(slug);
    }

    public QuantityMenuConfig getQuantityMenuConfig() {
        return quantityMenuConfig;
    }

    public String getMessage(String key) {
        if (mainConfig == null) {
            return "";
        }
        return mainConfig.getString("messages." + key, "");
    }

    public boolean isCloseOnPurchase() {
        if (mainConfig == null) {
            return true;
        }
        return mainConfig.getBoolean("behavior.close-on-purchase", true);
    }

    private void ensureDefaults() {
        ensureResource("categories.yml");
        ensureResource("shops/end.yml");
        ensureResource("shops/nether.yml");
        ensureResource("shops/valuables.yml");
        ensureResource("shops/food.yml");
        ensureResource("shops/shards.yml");
    }

    private void ensureResource(String path) {
        File target = new File(plugin.getDataFolder(), path);
        if (!target.exists()) {
            plugin.saveResource(path, false);
        }
    }

    private File getCategoriesFile() {
        return new File(plugin.getDataFolder(), "categories.yml");
    }

    private File getShopsFolder() {
        return new File(plugin.getDataFolder(), "shops");
    }

    private Map<String, CategoryDefinition> loadCategories(FileConfiguration categoriesConfig) {
        Map<String, CategoryDefinition> loaded = new LinkedHashMap<>();
        ConfigurationSection section = categoriesConfig.getConfigurationSection("categories");
        if (section == null) {
            return loaded;
        }

        for (String key : section.getKeys(false)) {
            ConfigurationSection entry = section.getConfigurationSection(key);
            if (entry == null) {
                continue;
            }

            Material material = parseMaterial(entry.getString("material"), Material.STONE,
                    "categories." + key + ".material");
            int slot = entry.getInt("slot", -1);
            String name = entry.getString("name", material.name());
            List<String> lore = entry.getStringList("lore");

            if (slot < 0 || slot >= mainMenuConfig.getSize()) {
                warn("Invalid slot for category " + key + ": " + slot);
                continue;
            }

            loaded.put(key, new CategoryDefinition(key, material, name, lore, slot));
        }

        return loaded;
    }

    private Map<Integer, CategoryDefinition> buildCategorySlotMap(Map<String, CategoryDefinition> categories) {
        Map<Integer, CategoryDefinition> slotMap = new HashMap<>();
        for (CategoryDefinition category : categories.values()) {
            slotMap.put(category.getSlot(), category);
        }
        return slotMap;
    }

    private Map<String, ShopDefinition> loadShops() {
        Map<String, ShopDefinition> loaded = new LinkedHashMap<>();
        File folder = getShopsFolder();
        if (!folder.exists()) {
            folder.mkdirs();
        }

        File[] files = folder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) {
            return loaded;
        }

        for (File file : files) {
            String slug = file.getName().substring(0, file.getName().length() - 4);
            YamlConfiguration shopConfig = YamlConfiguration.loadConfiguration(file);
            MenuConfig menuConfig = parseMenuConfig(shopConfig, "gui", 54, "&8Shop");
            Map<Integer, ShopItem> itemsBySlot = new HashMap<>();

            ConfigurationSection itemsSection = shopConfig.getConfigurationSection("items");
            if (itemsSection != null) {
                for (String itemKey : itemsSection.getKeys(false)) {
                    ConfigurationSection itemSection = itemsSection.getConfigurationSection(itemKey);
                    if (itemSection == null) {
                        continue;
                    }

                    Material material = parseMaterial(itemSection.getString("material"), Material.STONE,
                            "shops." + slug + ".items." + itemKey + ".material");
                    String name = itemSection.getString("name", material.name());
                    List<String> lore = itemSection.getStringList("lore");
                    double price = itemSection.getDouble("price", -1D);
                    CurrencyType currencyType = CurrencyType.fromString(itemSection.getString("currency"));
                    int slot = itemSection.getInt("slot", -1);

                    if (price < 0) {
                        warn("Invalid price for item " + itemKey + " in shop " + slug);
                        continue;
                    }
                    if (currencyType == null) {
                        warn("Invalid currency for item " + itemKey + " in shop " + slug);
                        continue;
                    }
                    if (slot < 0 || slot >= menuConfig.getSize()) {
                        warn("Invalid slot for item " + itemKey + " in shop " + slug + ": " + slot);
                        continue;
                    }

                    itemsBySlot.put(slot, new ShopItem(itemKey, material, name, lore, price, currencyType, slot));
                }
            }

            loaded.put(slug, new ShopDefinition(slug, menuConfig, itemsBySlot));
        }

        return loaded;
    }

    private QuantityMenuConfig loadQuantityMenuConfig() {
        ConfigurationSection section = mainConfig.getConfigurationSection("quantity-menu");
        if (section == null) {
            return new QuantityMenuConfig("&8Select quantity", 27,
                    parseBorder(mainConfig, "quantity-menu.border", 27), 1, 64, 13,
                    List.of(), 16, new ItemStack(Material.LIME_DYE), 10, new ItemStack(Material.BARRIER),
                    new HashMap<>(), new HashMap<>());
        }

        int size = MenuLayoutUtil.normalizeSize(section.getInt("size", 27), 27);
        String title = section.getString("title", "&8Select quantity");
        int minAmount = section.getInt("min-amount", 1);
        int maxAmount = section.getInt("max-amount", 64);
        int displaySlot = section.getInt("display.slot", 13);
        List<String> displayLore = section.getStringList("display.lore");

        MenuBorder border = parseBorder(mainConfig, "quantity-menu.border", size);

        ConfigurationSection confirmSection = section.getConfigurationSection("buttons.confirm");
        ItemStack confirmItem = parseButtonItem(confirmSection, Material.LIME_DYE, "&aConfirm");
        int confirmSlot = confirmSection != null ? confirmSection.getInt("slot", 16) : 16;

        ConfigurationSection cancelSection = section.getConfigurationSection("buttons.cancel");
        ItemStack cancelItem = parseButtonItem(cancelSection, Material.BARRIER, "&cCancel");
        int cancelSlot = cancelSection != null ? cancelSection.getInt("slot", 10) : 10;

        Map<Integer, Integer> deltaBySlot = new HashMap<>();
        Map<Integer, ItemStack> changeButtons = new HashMap<>();
        List<Map<?, ?>> changes = section.getMapList("buttons.changes");
        for (Map<?, ?> change : changes) {
            Object slotValue = change.get("slot");
            Object amountValue = change.get("amount");
            Object materialValue = change.get("material");
            Object nameValue = change.get("name");
            Object loreValue = change.get("lore");

            if (!(slotValue instanceof Number) || !(amountValue instanceof Number)) {
                continue;
            }

            int slot = ((Number) slotValue).intValue();
            int amount = ((Number) amountValue).intValue();
            String materialName = materialValue == null ? Material.STONE.name() : materialValue.toString();
            String name = nameValue == null ? "" : nameValue.toString();

            Material material = parseMaterial(materialName, Material.STONE, "quantity-menu.buttons.changes");
            List<String> lore = loreValue instanceof List ? (List<String>) loreValue : List.of();

            ItemStack button = ItemFactory.createButtonItem(material, name, lore);
            deltaBySlot.put(slot, amount);
            changeButtons.put(slot, button);
        }

        return new QuantityMenuConfig(title, size, border, minAmount, maxAmount, displaySlot, displayLore,
                confirmSlot, confirmItem, cancelSlot, cancelItem, deltaBySlot, changeButtons);
    }

    private MenuConfig parseMenuConfig(FileConfiguration config, String basePath, int defaultSize, String defaultTitle) {
        int size = MenuLayoutUtil.normalizeSize(config.getInt(basePath + ".size", defaultSize), defaultSize);
        String title = config.getString(basePath + ".title", defaultTitle);
        MenuBorder border = parseBorder(config, basePath + ".border", size);
        return new MenuConfig(title, size, border);
    }

    private MenuBorder parseBorder(FileConfiguration config, String path, int size) {
        String materialName = config.getString(path + ".material", "GRAY_STAINED_GLASS_PANE");
        Material material = parseMaterial(materialName, Material.GRAY_STAINED_GLASS_PANE, path + ".material");
        String name = config.getString(path + ".name", " ");
        List<String> lore = config.getStringList(path + ".lore");
        List<Integer> slotList = config.getIntegerList(path + ".slots");
        Set<Integer> slots = new HashSet<>();
        for (Integer slot : slotList) {
            if (slot != null) {
                slots.add(slot);
            }
        }
        if (slots.isEmpty()) {
            slots = MenuLayoutUtil.getDefaultBorderSlots(size);
        }
        boolean fillEmpty = config.getBoolean(path + ".fill-empty", false);
        return new MenuBorder(material, name, lore, slots, fillEmpty);
    }

    private ItemStack parseButtonItem(ConfigurationSection section, Material fallback, String fallbackName) {
        if (section == null) {
            return ItemFactory.createButtonItem(fallback, fallbackName, List.of());
        }
        String materialName = section.getString("material", fallback.name());
        Material material = parseMaterial(materialName, fallback, section.getCurrentPath() + ".material");
        String name = section.getString("name", fallbackName);
        List<String> lore = section.getStringList("lore");
        return ItemFactory.createButtonItem(material, name, lore);
    }

    private Material parseMaterial(String name, Material fallback, String context) {
        if (name == null) {
            warn("Missing material for " + context + ", using " + fallback.name());
            return fallback;
        }
        Material material = Material.matchMaterial(name);
        if (material == null) {
            warn("Invalid material " + name + " for " + context + ", using " + fallback.name());
            return fallback;
        }
        return material;
    }

    private void warn(String message) {
        Logger logger = plugin.getLogger();
        if (logger != null) {
            logger.warning(message);
        }
    }
}
