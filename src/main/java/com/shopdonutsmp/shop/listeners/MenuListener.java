package com.shopdonutsmp.shop.listeners;

import com.shopdonutsmp.shop.gui.MenuManager;
import com.shopdonutsmp.shop.gui.holders.MainMenuHolder;
import com.shopdonutsmp.shop.gui.holders.QuantityMenuHolder;
import com.shopdonutsmp.shop.gui.holders.ShopMenuHolder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.InventoryHolder;

public class MenuListener implements Listener {

    private final MenuManager menuManager;

    public MenuListener(MenuManager menuManager) {
        this.menuManager = menuManager;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();
        if (!(holder instanceof MainMenuHolder || holder instanceof ShopMenuHolder || holder instanceof QuantityMenuHolder)) {
            return;
        }

        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        int rawSlot = event.getRawSlot();
        if (rawSlot < 0 || rawSlot >= event.getInventory().getSize()) {
            return;
        }

        Player player = (Player) event.getWhoClicked();

        if (holder instanceof MainMenuHolder) {
            menuManager.handleMainMenuClick(player, rawSlot);
            return;
        }

        if (holder instanceof ShopMenuHolder) {
            String shopSlug = ((ShopMenuHolder) holder).getShopSlug();
            menuManager.handleShopMenuClick(player, shopSlug, rawSlot);
            return;
        }

        if (holder instanceof QuantityMenuHolder) {
            menuManager.handleQuantityMenuClick(player, rawSlot);
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();
        if (!(holder instanceof MainMenuHolder || holder instanceof ShopMenuHolder || holder instanceof QuantityMenuHolder)) {
            return;
        }

        int size = event.getInventory().getSize();
        for (int rawSlot : event.getRawSlots()) {
            if (rawSlot < size) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getInventory().getHolder() instanceof QuantityMenuHolder) {
            menuManager.clearSession(event.getPlayer().getUniqueId());
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        menuManager.clearSession(event.getPlayer().getUniqueId());
    }
}
