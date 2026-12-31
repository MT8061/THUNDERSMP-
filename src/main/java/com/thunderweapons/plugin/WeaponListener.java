package com.thunderweapons.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemDespawnEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

public final class WeaponListener implements Listener {

    private final ThunderWeaponsPlugin plugin;

    public WeaponListener(ThunderWeaponsPlugin plugin) {
        this.plugin = plugin;
    }

    private String getWeaponId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(plugin.weaponIdKey(), PersistentDataType.STRING);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getInventory().getType() != InventoryType.ENDER_CHEST) return;

        ItemStack candidate = event.getCurrentItem();
        if (candidate == null || getWeaponId(candidate) == null) {
            candidate = event.getCursor();
        }
        String weaponId = getWeaponId(candidate);
        if (weaponId == null) return;

        event.setCancelled(true);
        plugin.tracker().setFrozen(weaponId, true);

        ItemMeta meta = candidate.getItemMeta();
        meta.getPersistentDataContainer().set(plugin.frozenKey(), PersistentDataType.BYTE, (byte) 1);
        candidate.setItemMeta(meta);

        event.getWhoClicked().sendMessage(Component.text(
                "Enderchest allowed nahi hai! " + weaponId + " FROZEN ho gaya. Admin: /" + weaponId + " unfreeze",
                NamedTextColor.RED
        ));
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        ItemStack item = event.getItem();
        String weaponId = getWeaponId(item);
        if (weaponId == null) return;

        Byte frozen = item.getItemMeta().getPersistentDataContainer().get(plugin.frozenKey(), PersistentDataType.BYTE);
        if ((frozen != null && frozen == 1) || plugin.tracker().isFrozen(weaponId)) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(Component.text("Yeh weapon FROZEN hai!", NamedTextColor.RED));
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        Item itemEntity = event.getItemDrop();
        String weaponId = getWeaponId(itemEntity.getItemStack());
        if (weaponId == null) return;

        itemEntity.setUnlimitedLifetime(true);
        plugin.tracker().updateLocation(weaponId, itemEntity.getLocation());

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!itemEntity.isValid()) {
                    cancel();
                    return;
                }
                Location loc = itemEntity.getLocation();
                plugin.tracker().updateLocation(weaponId, loc);

                World world = loc.getWorld();
                if (loc.getY() < world.getMinHeight()) {
                    Location safe = findSafeLocation(world, loc.getBlockX(), loc.getBlockZ());
                    itemEntity.teleport(safe);
                    plugin.tracker().updateLocation(weaponId, safe);
                }
            }
        }.runTaskTimer(plugin, 10L, 10L);
    }

    @EventHandler
    public void onDespawn(ItemDespawnEvent event) {
        if (getWeaponId(event.getEntity().getItemStack()) != null) {
            event.setCancelled(true);
        }
    }

    private Location findSafeLocation(World world, int x, int z) {
        int startY = Math.max(world.getMinHeight() + 1, world.getSeaLevel());
        for (int y = startY; y < world.getMaxHeight() - 2; y++) {
            Block ground = world.getBlockAt(x, y, z);
            Block above1 = world.getBlockAt(x, y + 1, z);
            if (ground.getType().isSolid() && above1.getType() == Material.AIR) {
                return new Location(world, x + 0.5, y + 1.2, z + 0.5);
            }
        }
        return world.getSpawnLocation();
    }
}
