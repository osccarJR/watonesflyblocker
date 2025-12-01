package com.watones.minecraft.watonesflyblocker;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.managers.RegionManager;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.Location;

import java.util.*;

public class RegionListener implements Listener {

    private final Set<UUID> blockedPlayers = new HashSet<>();

    // Cache del permiso de bypass para no llamar a LuckPerms cada movimiento
    private final Map<UUID, Boolean> bypassCache = new HashMap<>();

    private final WorldGuardPlugin worldGuard;
    private List<String> blockedRegions;

    public RegionListener(WorldGuardPlugin worldGuard) {
        this.worldGuard = worldGuard;
        reloadConfigCache();
    }

    // Se llama desde el main cuando haces /flyblockreload
    public void reloadConfigCache() {
        this.blockedRegions = new ArrayList<>(
                WatonesFlyBlocker.getInstance().getConfig().getStringList("blocked-regions")
        );
    }

    private boolean hasBypassCached(Player player) {
        UUID id = player.getUniqueId();
        Boolean cached = bypassCache.get(id);

        if (cached != null) {
            return cached;
        }

        boolean bypass = player.hasPermission("watonesflyblocker.bypass")
                || player.getGameMode() == GameMode.CREATIVE;

        bypassCache.put(id, bypass);
        return bypass;
    }

    private void invalidateCache(UUID uuid) {
        bypassCache.remove(uuid);
        blockedPlayers.remove(uuid);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        invalidateCache(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        invalidateCache(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onPlayerGameModeChange(PlayerGameModeChangeEvent event) {
        // El gamemode afecta al bypass (creative), así que forzamos recálculo
        invalidateCache(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null) return;

        // Ignorar cambios solo de rotación
        if (from.getBlockX() == to.getBlockX()
                && from.getBlockY() == to.getBlockY()
                && from.getBlockZ() == to.getBlockZ()) {
            return;
        }

        Player player = event.getPlayer();

        // === 1) Bypass cacheado (LUCKPERMS YA NO SE LLAMA CADA MOVE) ===
        if (hasBypassCached(player)) return;


        if (!player.isFlying() && !player.getAllowFlight()) {
            blockedPlayers.remove(player.getUniqueId());
            return;
        }

        RegionManager manager = WorldGuard.getInstance()
                .getPlatform()
                .getRegionContainer()
                .get(BukkitAdapter.adapt(player.getWorld()));
        if (manager == null) return;

        BlockVector3 toVector = BlockVector3.at(to.getX(), to.getY(), to.getZ());
        BlockVector3 fromVector = BlockVector3.at(from.getX(), from.getY(), from.getZ());

        ApplicableRegionSet toRegions = manager.getApplicableRegions(toVector);
        ApplicableRegionSet fromRegions = manager.getApplicableRegions(fromVector);

        boolean isInBlockedNow = toRegions.getRegions().stream()
                .anyMatch(r -> blockedRegions.contains(r.getId()));
        boolean wasInBlockedBefore = fromRegions.getRegions().stream()
                .anyMatch(r -> blockedRegions.contains(r.getId()));

        UUID id = player.getUniqueId();

        if (isInBlockedNow) {
            if (!blockedPlayers.contains(id) && player.isFlying()) {
                player.setFlying(false);
                player.setAllowFlight(false);
                String msg = WatonesFlyBlocker.getInstance().getConfig()
                        .getString("fly-disabled-message", "&cNo puedes volar en esta zona.");
                player.sendMessage(msg.replace("&", "§"));
                blockedPlayers.add(id);
            }
        } else if (wasInBlockedBefore) {
            // Ha salido de una región bloqueada
            blockedPlayers.remove(id);
        }
    }
}
