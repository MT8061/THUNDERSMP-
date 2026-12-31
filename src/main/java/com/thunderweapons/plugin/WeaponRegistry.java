package com.thunderweapons.plugin;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.io.File;
import java.util.*;

public final class WeaponRegistry {

    public record WeaponSpec(String id, String displayName, Material material, int customModelData, int cooldownSeconds) {}

    private final ThunderWeaponsPlugin plugin;
    private final Map<String, WeaponSpec> weapons = new LinkedHashMap<>();
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    public WeaponRegistry(ThunderWeaponsPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        weapons.clear();
        File file = new File(plugin.getDataFolder(), "weapons.yml");
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = cfg.getConfigurationSection("weapons");
        if (section == null) return;

        for (String key : section.getKeys(false)) {
            String id = key.toLowerCase(Locale.ROOT);
            String name = section.getString(key + ".name", id);
            Material mat = Material.matchMaterial(section.getString(key + ".material", "NETHERITE_SWORD"));
            if (mat == null) mat = Material.NETHERITE_SWORD;
            int cmd = section.getInt(key + ".custom-model-data", 0);
            int cd = section.getInt(key + ".cooldown-seconds", 5);
            weapons.put(id, new WeaponSpec(id, name, mat, cmd, cd));
        }
    }

    public Set<String> getWeaponIds() {
        return Collections.unmodifiableSet(weapons.keySet());
    }

    public WeaponSpec get(String id) {
        return weapons.get(id.toLowerCase(Locale.ROOT));
    }

    public ItemStack createItem(String id) {
        WeaponSpec spec = get(id);
        if (spec == null) return null;

        ItemStack item = new ItemStack(spec.material());
        ItemMeta meta = item.getItemMeta();
        meta.displayName(miniMessage.deserialize(spec.displayName()));
        if (spec.customModelData() > 0) {
            meta.setCustomModelData(spec.customModelData());
        }
        meta.getPersistentDataContainer().set(plugin.weaponIdKey(), PersistentDataType.STRING, spec.id());
        meta.getPersistentDataContainer().set(plugin.frozenKey(), PersistentDataType.BYTE, (byte) 0);
        item.setItemMeta(meta);
        return item;
    }
}
