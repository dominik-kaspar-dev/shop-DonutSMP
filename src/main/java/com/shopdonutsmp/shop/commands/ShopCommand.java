package com.shopdonutsmp.shop.commands;

import com.shopdonutsmp.shop.ShopDonutSMP;
import com.shopdonutsmp.shop.config.ConfigManager;
import com.shopdonutsmp.shop.gui.MenuManager;
import com.shopdonutsmp.shop.util.TextUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public class ShopCommand implements CommandExecutor, TabCompleter {

    private final ShopDonutSMP plugin;
    private final MenuManager menuManager;
    private final ConfigManager configManager;

    public ShopCommand(ShopDonutSMP plugin, MenuManager menuManager, ConfigManager configManager) {
        this.plugin = plugin;
        this.menuManager = menuManager;
        this.configManager = configManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("shop.admin")) {
                sender.sendMessage(TextUtil.colorize(configManager.getMessage("no-permission")));
                return true;
            }
            plugin.reloadPlugin();
            sender.sendMessage(TextUtil.colorize(configManager.getMessage("reloaded")));
            return true;
        }

        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can open the shop.");
            return true;
        }

        Player player = (Player) sender;
        if (!player.hasPermission("shop.use")) {
            player.sendMessage(TextUtil.colorize(configManager.getMessage("no-permission")));
            return true;
        }

        menuManager.openMainMenu(player);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && sender.hasPermission("shop.admin")) {
            List<String> options = new ArrayList<>();
            if ("reload".startsWith(args[0].toLowerCase())) {
                options.add("reload");
            }
            return options;
        }
        return Collections.emptyList();
    }
}
