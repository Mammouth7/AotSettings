package org.example;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin implements Listener, CommandExecutor {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getCommand("aotsettings").setExecutor(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player) {
            openMenu((Player) sender);
        }
        return true;
    }

    public void openMenu(Player player) {
        String title = getConfig().getString("menu-title").replace("&", "§");
        int size = getConfig().getInt("menu-rows") * 9;
        Inventory inv = Bukkit.createInventory(null, size, title);

        ConfigurationSection items = getConfig().getConfigurationSection("items");
        if (items != null) {
            for (String key : items.getKeys(false)) {
                Material mat = Material.valueOf(items.getString(key + ".material").toUpperCase());
                ItemStack item = new ItemStack(mat);
                ItemMeta meta = item.getItemMeta();
                meta.setDisplayName(items.getString(key + ".name").replace("&", "§"));
                item.setItemMeta(meta);
                inv.setItem(items.getInt(key + ".slot"), item);
            }
        }
        player.openInventory(inv);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        String title = getConfig().getString("menu-title").replace("&", "§");
        if (!event.getView().getTitle().equals(title)) return;

        event.setCancelled(true); // Empêche de voler l'item
        if (event.getCurrentItem() == null || event.getClickedInventory() == null) return;

        ConfigurationSection items = getConfig().getConfigurationSection("items");
        for (String key : items.getKeys(false)) {
            if (event.getSlot() == items.getInt(key + ".slot")) {
                Player player = (Player) event.getWhoClicked();
                String cmd = items.getString(key + ".command").replace("%player%", player.getName());
                player.performCommand(cmd);
                player.closeInventory();
                break;
            }
        }
    }
}