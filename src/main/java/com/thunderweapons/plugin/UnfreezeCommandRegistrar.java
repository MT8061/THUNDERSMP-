package com.thunderweapons.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandMap;
import org.bukkit.command.defaults.BukkitCommand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.lang.reflect.Field;
import java.util.List;

public final class UnfreezeCommandRegistrar {

    private UnfreezeCommandRegistrar() {}

    public static void registerAll(ThunderWeaponsPlugin plugin) {
        CommandMap map = getCommandMap();
        if (map == null) return;

        for (String weaponId : plugin.registry().getWeaponIds()) {
            BukkitCommand cmd = new BukkitCommand(weaponId) {
                @Override
                public boolean execute(org.bukkit.command.CommandSender sender, String commandLabel, String[] args) {
                    if (!sender.hasPermission("thunderweapons.admin")) {
                        sender.sendMessage(Component.text("Sirf admin unfreeze kar sakta hai.", NamedTextColor.RED));
                        return true;
                    }
                    if (args.length != 1 || !args[0].equalsIgnoreCase("unfreeze")) {
                        sender.sendMessage(Component.text("Usage: /" + weaponId + " unfreeze", NamedTextColor.YELLOW));
                        return true;
                    }

                    plugin.tracker().setFrozen(weaponId, false);
                    if (sender instanceof Player player) {
                        for (ItemStack item : player.getInventory().getContents()) {
                            if (item == null || !item.hasItemMeta()) continue;
                            ItemMeta meta = item.getItemMeta();
                            String id = meta.getPersistentDataContainer().get(plugin.weaponIdKey(), PersistentDataType.STRING);
                            if (weaponId.equalsIgnoreCase(id)) {
                                meta.getPersistentDataContainer().set(plugin.frozenKey(), PersistentDataType.BYTE, (byte) 0);
                                item.setItemMeta(meta);
                            }
                        }
                    }
                    sender.sendMessage(Component.text(weaponId + " unfrozen!", NamedTextColor.GREEN));
                    return true;
                }

                @Override
                public List<String> tabComplete(org.bukkit.command.CommandSender sender, String alias, String[] args) {
                    return args.length == 1 ? List.of("unfreeze") : List.of();
                }
            };
            map.register("thunderweapons", cmd);
        }
    }

    private static CommandMap getCommandMap() {
        try {
            Field f = Bukkit.getServer().getClass().getDeclaredField("commandMap");
            f.setAccessible(true);
            return (CommandMap) f.get(Bukkit.getServer());
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }
}
