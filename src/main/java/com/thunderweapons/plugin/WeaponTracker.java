package com.thunderweapons.plugin;

import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class WeaponTracker {

    private final ThunderWeaponsPlugin plugin;
    private final File file;
    private final YamlConfiguration data;
    private final Map<String, String> lastLocations = new ConcurrentHashMap<>();
    private final Map<String, Boolean> frozenStates = new ConcurrentHashMap<>();

    public WeaponTracker(ThunderWeaponsPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "tracker.yml");
        this.data = YamlConfiguration.loadConfiguration(file);
        for (String id : data.getKeys(false)) {
            String loc = data.getString(id + ".location");
            if (loc != null) lastLocations.put(id.toLowerCase(Locale.ROOT), loc);
            frozenStates.put(id.toLowerCase(Locale.ROOT), data.getBoolean(id + ".frozen", false));
        }
    }

    public void updateLocation(String weaponId, Location loc) {
        String formatted = loc.getWorld().getName() + " @ " + loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ();
        lastLocations.put(weaponId.toLowerCase(Locale.ROOT), formatted);
    }

    public String getLocation(String weaponId) {
        return lastLocations.get(weaponId.toLowerCase(Locale.ROOT));
    }

    public void setFrozen(String weaponId, boolean frozen) {
        frozenStates.put(weaponId.toLowerCase(Locale.ROOT), frozen);
    }

    public boolean isFrozen(String weaponId) {
        return frozenStates.getOrDefault(weaponId.toLowerCase(Locale.ROOT), false);
    }

    public void save() {
        for (Map.Entry<String, String> e : lastLocations.entrySet()) {
            data.set(e.getKey() + ".location", e.getValue());
        }
        for (Map.Entry<String, Boolean> e : frozenStates.entrySet()) {
            data.set(e.getKey() + ".frozen", e.getValue());
        }
        try {
            data.save(file);
        } catch (IOException ex) {
            plugin.getLogger().warning("Failed to save tracker.yml: " + ex.getMessage());
        }
    }
}
