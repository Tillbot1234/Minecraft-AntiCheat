package de.tillbot.anticheat.core;

import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import de.tillbot.anticheat.ai.AiCore;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.plugin.java.JavaPlugin;

/** Connects conservative movement heuristics to trusted Paper player movement events. */
public final class SuspicionListener implements Listener {
    private final JavaPlugin plugin;
    private final DetectionEngine engine;
    private final MovementDetector movementDetector;
    private final PendingAlertQueue pendingAlerts;
    private final Set<String> protectedPlayerNames;
    private final Set<UUID> protectedPlayerIds;
    private final double minimumTps;
    private final Map<UUID, SamplePoint> previous = new HashMap<>();

    public SuspicionListener(JavaPlugin plugin, DetectionEngine engine,
                             MovementDetector movementDetector, AiCore aiCore, PendingAlertQueue pendingAlerts) {
        this.plugin = plugin;
        this.engine = engine;
        this.movementDetector = movementDetector;
        this.pendingAlerts = pendingAlerts;
        this.minimumTps = plugin.getConfig().getDouble("anti-cheat.minimum-tps", 17.0);
        Set<String> protectedNames = aiCore.getBotProfiles().stream()
                .map(profile -> profile.getDisplayName().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
        protectedNames.addAll(plugin.getConfig().getStringList("trusted-player-names").stream()
                .map(name -> name.toLowerCase(Locale.ROOT)).collect(Collectors.toSet()));
        this.protectedPlayerNames = Set.copyOf(protectedNames);
        Set<UUID> trustedIds = new HashSet<>();
        for (String value : plugin.getConfig().getStringList("trusted-player-uuids")) {
            try {
                trustedIds.add(UUID.fromString(value));
            } catch (IllegalArgumentException exception) {
                plugin.getLogger().warning("Ignoring invalid trusted-player UUID in config: " + value);
            }
        }
        this.protectedPlayerIds = Set.copyOf(trustedIds);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        UUID id = player.getUniqueId();
        if (protectedPlayerNames.contains(player.getName().toLowerCase(Locale.ROOT))
                || protectedPlayerIds.contains(id)) {
            previous.remove(id);
            movementDetector.forget(id);
            engine.forget(id);
            return;
        }
        if (event instanceof PlayerTeleportEvent) {
            previous.remove(id);
            movementDetector.forget(id);
            return;
        }

        Location to = event.getTo();
        if (to == null || to.getWorld() == null) return;

        long nowMillis = System.currentTimeMillis();
        SamplePoint last = previous.put(id, new SamplePoint(to.clone(), nowMillis));
        if (last == null || last.location.getWorld() == null
                || !last.location.getWorld().equals(to.getWorld())) return;

        // Measure the full displacement since the previous sample, not just this event's from/to delta.
        double dx = to.getX() - last.location.getX();
        double dz = to.getZ() - last.location.getZ();
        double dy = to.getY() - last.location.getY();
        long elapsedMillis = Math.max(1L, nowMillis - last.timeMillis);
        double elapsedTicks = Math.max(1.0, elapsedMillis / 50.0);
        double horizontalSpeedPerTick = Math.sqrt(dx * dx + dz * dz) / elapsedTicks;
        double verticalRisePerTick = dy / elapsedTicks;
        if (Math.abs(dx) < 0.001 && Math.abs(dy) < 0.001 && Math.abs(dz) < 0.001) return;

        boolean speedEffect = player.hasPotionEffect(PotionEffectType.SPEED);
        boolean levitating = player.hasPotionEffect(PotionEffectType.LEVITATION);
        boolean velocityAffected = player.getVelocity().lengthSquared() > 0.04;
        boolean flightAllowed = player.getAllowFlight() || player.isFlying();
        boolean gliding = player.isGliding();
        boolean swimming = player.isSwimming();
        boolean inVehicle = player.isInsideVehicle();
        double[] tps = Bukkit.getTPS();
        boolean serverLagging = tps.length > 0 && tps[0] < minimumTps;

        MovementSample sample = new MovementSample(Instant.ofEpochMilli(nowMillis),
                horizontalSpeedPerTick, verticalRisePerTick, player.isOnGround(),
                inVehicle, gliding, swimming, levitating, velocityAffected,
                false, serverLagging, speedEffect, flightAllowed);
        movementDetector.observe(id, sample).ifPresent(signal -> {
            DetectionResult result = engine.evaluate(id, signal, signal.getObservedAt());
            notifyAdmins(player, result, signal);
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        previous.remove(id);
        movementDetector.forget(id);
        engine.forget(id);
    }

    private void notifyAdmins(Player player, DetectionResult result, DetectionSignal signal) {
        if (result.getAction() == DetectionResult.Action.NONE) return;
        String message = "[AntiCheat] Verdacht bei " + player.getName()
                + ": " + signal.getDescription()
                + " (Score " + Math.round(result.getSuspicionScore()) + "/100, Belege "
                + result.getEvidenceCount() + "). Bitte manuell prüfen; keine automatische Strafe.";
        plugin.getLogger().warning(message);
        pendingAlerts.notifyOwner(message);
        Bukkit.getOnlinePlayers().stream()
                .filter(p -> p.hasPermission("anticheat.bot.admin")
                        && !p.getName().equalsIgnoreCase("OskarTillmann"))
                .forEach(p -> p.sendMessage(message));
    }

    private static final class SamplePoint {
        private final Location location;
        private final long timeMillis;
        private SamplePoint(Location location, long timeMillis) {
            this.location = location;
            this.timeMillis = timeMillis;
        }
    }
}
