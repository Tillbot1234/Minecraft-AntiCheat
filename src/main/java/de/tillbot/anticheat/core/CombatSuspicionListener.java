package de.tillbot.anticheat.core;

import java.time.Instant;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

/** Server-measured reach observations; alerts only, never cancels attacks or punishes players. */
public final class CombatSuspicionListener implements Listener {
    private static final String ALERT_PLAYER = "OskarTillmann";
    private final JavaPlugin plugin;
    private final DetectionEngine engine;
    private final ReachDetector reachDetector;
    private final PendingAlertQueue pendingAlerts;
    private final Set<String> trustedNames;
    private final Set<UUID> trustedIds;
    private final double allowedReach;
    private final double minimumTps;

    public CombatSuspicionListener(JavaPlugin plugin, DetectionEngine engine, ReachDetector reachDetector, PendingAlertQueue pendingAlerts) {
        this.plugin = plugin;
        this.engine = engine;
        this.reachDetector = reachDetector;
        this.pendingAlerts = pendingAlerts;
        this.allowedReach = plugin.getConfig().getDouble("anti-cheat.reach.allowed-distance", 3.25);
        this.minimumTps = plugin.getConfig().getDouble("anti-cheat.minimum-tps", 17.0);
        this.trustedNames = new HashSet<>(plugin.getConfig().getStringList("trusted-player-names").stream()
                .map(name -> name.toLowerCase(Locale.ROOT)).collect(Collectors.toSet()));
        Set<UUID> ids = new HashSet<>();
        for (String value : plugin.getConfig().getStringList("trusted-player-uuids")) {
            try { ids.add(UUID.fromString(value)); }
            catch (IllegalArgumentException ignored) { /* invalid UUID is ignored */ }
        }
        this.trustedIds = Set.copyOf(ids);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker)) return;
        Entity target = event.getEntity();
        if (!(target instanceof Player)) return;
        if (isTrusted(attacker)) return;

        double[] tps = Bukkit.getTPS();
        if (tps.length > 0 && tps[0] < minimumTps) {
            reachDetector.observe(attacker.getUniqueId(), 0.0, allowedReach, true, Instant.now());
            return;
        }

        org.bukkit.Location eye = attacker.getEyeLocation();
        org.bukkit.util.BoundingBox box = target.getBoundingBox();
        double nearestX = Math.max(box.getMinX(), Math.min(box.getMaxX(), eye.getX()));
        double nearestY = Math.max(box.getMinY(), Math.min(box.getMaxY(), eye.getY()));
        double nearestZ = Math.max(box.getMinZ(), Math.min(box.getMaxZ(), eye.getZ()));
        double dx = eye.getX() - nearestX;
        double dy = eye.getY() - nearestY;
        double dz = eye.getZ() - nearestZ;
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

        reachDetector.observe(attacker.getUniqueId(), distance, allowedReach, false, Instant.now())
                .ifPresent(signal -> {
                    DetectionResult result = engine.evaluate(attacker.getUniqueId(), signal, signal.getObservedAt());
                    if (result.getAction() == DetectionResult.Action.NONE) return;
                    String message = "[AntiCheat] Reach-Auffälligkeit bei " + attacker.getName()
                            + " gegen " + target.getName() + " (Score "
                            + Math.round(result.getSuspicionScore()) + "/100). Bitte manuell prüfen.";
                    plugin.getLogger().warning(message);
                    pendingAlerts.notifyOwner(message);
                    Bukkit.getOnlinePlayers().stream()
                            .filter(admin -> admin.hasPermission("anticheat.bot.admin")
                                    && !admin.getName().equalsIgnoreCase(ALERT_PLAYER))
                            .forEach(admin -> admin.sendMessage(message));
                });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        reachDetector.forget(event.getPlayer().getUniqueId());
        engine.forget(event.getPlayer().getUniqueId());
    }

    private boolean isTrusted(Player player) {
        return trustedNames.contains(player.getName().toLowerCase(Locale.ROOT))
                || trustedIds.contains(player.getUniqueId());
    }
}
