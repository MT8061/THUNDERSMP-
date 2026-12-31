package com.thunderweapons.plugin;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

public final class ThunderWeaponsPlugin extends JavaPlugin {

    private NamespacedKey weaponIdKey;
    private NamespacedKey frozenKey;
    private WeaponRegistry registry;
    private WeaponTracker tracker;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("weapons.yml", false);

        this.weaponIdKey = new NamespacedKey(this, "weapon_id");
        this.frozenKey = new NamespacedKey(this, "frozen");

        this.registry = new WeaponRegistry(this);
        this.tracker = new WeaponTracker(this);

        TsCommand tsCommand = new TsCommand(this);
        if (getCommand("ts") != null) {
            getCommand("ts").setExecutor(tsCommand);
            getCommand("ts").setTabCompleter(tsCommand);
        }

        UnfreezeCommandRegistrar.registerAll(this);
        getServer().getPluginManager().registerEvents(new WeaponListener(this), this);

        getLogger().info("THUNDERWEAPONS enabled with " + registry.getWeaponIds().size() + " weapon(s).");
    }

    @Override
    public void onDisable() {
        if (tracker != null) {
            tracker.save();
        }
    }

    public NamespacedKey weaponIdKey() { return weaponIdKey; }
    public NamespacedKey frozenKey() { return frozenKey; }
    public WeaponRegistry registry() { return registry; }
    public WeaponTracker tracker() { return tracker; }
}
