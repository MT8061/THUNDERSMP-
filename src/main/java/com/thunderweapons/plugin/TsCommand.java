package com.thunderweapons.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public final class TsCommand implements CommandExecutor, TabCompleter {

    private final ThunderWeaponsPlugin plugin;

    public TsCommand(ThunderWeaponsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(Component.text("Usage: /ts give <player> <weapon> | /ts track <weapon>", NamedTextColor.YELLOW));
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("give")) {
            if (!sender.hasPermission("thunderweapons.admin")) {
                sender.sendMessage(Component.text("Sirf admin hi weapon de sakta hai.", NamedTextColor.RED));
                return true;
            }
            if (args.length < 3) {
                sender.sendMessage(Component.text("Usage: /ts give <player> <weapon>", NamedTextColor.YELLOW));
                return true;
            }
            Player target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage(Component.text("Player online nahi hai.", NamedTextColor.RED));
                return true;
            }
            ItemStack item = plugin.registry().createItem(args[2]);
            if (item == null) {
                sender.sendMessage(Component.text("Unknown weapon: " + args[2], NamedTextColor.RED));
                return true;
            }
            target.getInventory().addItem(item);
            sender.sendMessage(Component.text("Given " + args[2] + " to " + target.getName(), NamedTextColor.GREEN));
            return true;
        }

        if (sub.equals("track")) {
            if (!sender.hasPermission("thunderweapons.track")) {
                sender.sendMessage(Component.text("Permission nahi hai.", NamedTextColor.RED));
                return true;
            }
            String weaponId = args[1].toLowerCase(Locale.ROOT);
            String loc = plugin.tracker().getLocation(weaponId);
            if (loc == null) {
                sender.sendMessage(Component.text("Is weapon ki koi dropped location record nahi hai.", NamedTextColor.GRAY));
            } else {
                sender.sendMessage(Component.text(weaponId + " last location: " + loc, NamedTextColor.AQUA));
            }
            return true;
        }

        return false;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return List.of("give", "track");
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
        }
        if ((args.length == 3 && args[0].equalsIgnoreCase("give")) || (args.length == 2 && args[0].equalsIgnoreCase("track"))) {
            return new ArrayList<>(plugin.registry().getWeaponIds());
        }
        return List.of();
    }
}
