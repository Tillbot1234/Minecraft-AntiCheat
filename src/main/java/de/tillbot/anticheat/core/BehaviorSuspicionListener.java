package de.tillbot.anticheat.core;

import java.time.Instant;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerAnimationType;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

/** Bridges conservative behavior heuristics to Paper/Bukkit events. */
public final class BehaviorSuspicionListener implements Listener {
    private static final String ALERT_PLAYER = "OskarTillmann";
    private final JavaPlugin plugin;
    private final DetectionEngine engine;
    private final PendingAlertQueue pendingAlerts;
    private final BehaviorPatternDetector detector;
    private final Set<String> trustedNames;
    private final Set<UUID> trustedIds;

    public BehaviorSuspicionListener(JavaPlugin plugin, DetectionEngine engine,
                                     BehaviorPatternDetector detector, PendingAlertQueue pendingAlerts) {
        this.plugin = plugin;
        this.engine = engine;
        this.detector = detector;
        this.pendingAlerts = pendingAlerts;
        this.trustedNames = new HashSet<>(plugin.getConfig().getStringList("trusted-player-names").stream()
                .map(name -> name.toLowerCase(Locale.ROOT)).collect(Collectors.toSet()));
        Set<UUID> ids = new HashSet<>();
        for (String value : plugin.getConfig().getStringList("trusted-player-uuids")) {
            try { ids.add(UUID.fromString(value)); }
            catch (IllegalArgumentException ignored) { /* invalid UUID is ignored */ }
        }
        this.trustedIds = Set.copyOf(ids);
    }

    @EventHandler
    public void onArmSwing(PlayerAnimationEvent event) {
        if (event.getAnimationType() != PlayerAnimationType.ARM_SWING) return;
        Player player = event.getPlayer();
        if (isTrusted(player)) return;
        detector.observeSwing(player.getUniqueId(), Instant.now())
                .ifPresent(signal -> report(player, signal));
    }

    @EventHandler(ignoreCancelled = true)
    public void onCombat(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker)
                || !(event.getEntity() instanceof Player target) || isTrusted(attacker)) return;
        detector.observeHit(attacker.getUniqueId(), target.getUniqueId(), Instant.now())
                .ifPresent(signal -> report(attacker, signal));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (isTrusted(player) || !isRateCheckMode(player)) return;
        Instant now = Instant.now();
        detector.observeBlockPlace(player.getUniqueId(), now).ifPresent(signal -> report(player, signal));
        int feetY = player.getLocation().getBlockY();
        if (event.getBlockPlaced().getY() == feetY - 1) {
            detector.observeUnderfootPlacement(player.getUniqueId(), now)
                    .ifPresent(signal -> report(player, signal));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (isTrusted(player) || !isRateCheckMode(player)) return;
        detector.observeBlockBreak(player.getUniqueId(), Instant.now())
                .ifPresent(signal -> report(player, signal));
    }

    private boolean isRateCheckMode(Player player) {
        return player.getGameMode() == GameMode.SURVIVAL || player.getGameMode() == GameMode.ADVENTURE;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        detector.forget(event.getPlayer().getUniqueId());
    }

    private boolean isTrusted(Player player) {
        return trustedNames.contains(player.getName().toLowerCase(Locale.ROOT))
                || trustedIds.contains(player.getUniqueId());
    }

    private void report(Player player, DetectionSignal signal) {
        DetectionResult result = engine.evaluate(player.getUniqueId(), signal, signal.getObservedAt());
        if (result.getAction() == DetectionResult.Action.NONE) return;
        String message = "[AntiCheat] " + signal.getType() + "-Muster bei " + player.getName()
                + ": " + signal.getDescription() + " (Score "
                + Math.round(result.getSuspicionScore()) + "/100). Bitte manuell prüfen.";
        plugin.getLogger().warning(message);
        pendingAlerts.notifyOwner(message);
        Bukkit.getOnlinePlayers().stream()
                .filter(admin -> admin.hasPermission("anticheat.bot.admin")
                        && !admin.getName().equalsIgnoreCase(ALERT_PLAYER))
                .forEach(admin -> admin.sendMessage(message));
    }
}
