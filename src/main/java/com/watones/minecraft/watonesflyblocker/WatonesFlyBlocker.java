package com.watones.minecraft.watonesflyblocker;

import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import org.bukkit.plugin.java.JavaPlugin;

public class WatonesFlyBlocker extends JavaPlugin {

    private static WatonesFlyBlocker instance;

    private RegionListener regionListener;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        WorldGuardPlugin wg = (WorldGuardPlugin) getServer()
                .getPluginManager()
                .getPlugin("WorldGuard");

        if (wg == null) {
            getLogger().severe("WorldGuard no encontrado, desactivando plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        regionListener = new RegionListener(wg);
        getServer().getPluginManager().registerEvents(regionListener, this);

        getCommand("flyblockreload").setExecutor(new ReloadCommand());

        getLogger().info("WatonesFlyBlocker activado correctamente.");
    }

    public static WatonesFlyBlocker getInstance() {
        return instance;
    }

    public RegionListener getRegionListener() {
        return regionListener;
    }

    public void reloadPluginConfig() {
        reloadConfig();
        if (regionListener != null) {
            regionListener.reloadConfigCache();
        }
    }
}
