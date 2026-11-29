package de.tillbot.anticheat.core;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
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
    private final Set<String> protectedPlayerNames;
    private final Set<UUID> protectedPlayerIds;
    private final Map<UUID, SamplePoint> previous = new HashMap<>();

    public SuspicionListener(JavaPlugin plugin, DetectionEngine engine, MovementDetector movementDetector, AiCore aiCore) {
        this.plugin = plugin;
        this.engine = engine;
        this.movementDetector = movementDetector;
        Set<String> protectedNames = aiCore.getBotProfiles().stream()
                .map(profile -> profile.getDisplayName().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
        // The server owner's account is trusted for anti-cheat scoring, but remains bannable by admins.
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
        if (protectedPlayerNames.contains(player.getName().toLowerCase(Locale.ROOT))\n                || protectedPlayerIds.contains(player.getUniqueId())) {
            UUID botId = player.getUniqueId();
            previous.remove(botId);
            movementDetector.forget(botId);
            engine.forget(botId);
            return;
        }
        if (event instanceof PlayerTeleportEvent) {
            previous.remove(event.getPlayer().getUniqueId());
            return;
        }
        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null || from.getWorld() == null || to.getWorld() == null
                || !from.getWorld().equals(to.getWorld())) return;
        double dx = to.getX() - from.getX();
        double dz = to.getZ() - from.getZ();
        double dy = to.getY() - from.getY();
        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
        if (horizontalDistance < 0.001 && Math.abs(dy) < 0.001) return;

        UUID id = player.getUniqueId();
        long nowMillis = System.currentTimeMillis();
        SamplePoint last = previous.put(id, new SamplePoint(to.clone(), nowMillis));
        if (last == null || !last.location.getWorld().equals(to.getWorld())) return;
        double elapsedTicks = Math.max(1.0, (nowMillis - last.timeMillis) / 50.0);
        // Normalize to a 50 ms server tick so ordinary walking is not mistaken for speed hacks.
        double horizontalSpeed = horizontalDistance / elapsedTicks;
        boolean speedEffect = player.hasPotionEffect(PotionEffectType.SPEED);
        boolean levitating = player.hasPotionEffect(PotionEffectType.LEVITATION);
        boolean velocityAffected = player.getVelocity().lengthSquared() > 0.04;
        boolean flightAllowed = player.getAllowFlight() || player.isFlying();
        boolean gliding = player.isGliding();
        boolean swimming = player.isSwimming();
        boolean inVehicle = player.isInsideVehicle();

        MovementSample sample = new MovementSample(Instant.ofEpochMilli(nowMillis),
                horizontalSpeed, dy, player.isOnGround(), inVehicle, gliding, swimming,
                levitating, velocityAffected, false, false, speedEffect, flightAllowed);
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
        Bukkit.getOnlinePlayers().stream()
                .filter(p -> p.hasPermission("anticheat.bot.admin"))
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