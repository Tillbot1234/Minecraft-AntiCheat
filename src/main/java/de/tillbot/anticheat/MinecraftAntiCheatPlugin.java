package de.tillbot.anticheat;

import de.tillbot.anticheat.ai.AiChatListener;
import de.tillbot.anticheat.ai.AiCore;
import de.tillbot.anticheat.ai.CitizensNpcManager;
import de.tillbot.anticheat.core.BehaviorPatternDetector;
import de.tillbot.anticheat.core.BehaviorSuspicionListener;
import de.tillbot.anticheat.core.CombatSuspicionListener;
import de.tillbot.anticheat.core.DetectionEngine;
import de.tillbot.anticheat.core.MovementDetector;
import de.tillbot.anticheat.core.PendingAlertQueue;
import de.tillbot.anticheat.core.ReachDetector;
import de.tillbot.anticheat.core.SuspicionListener;
import org.bukkit.plugin.java.JavaPlugin;

/** Paper plugin entry point with offline AI chat and server-observed anti-cheat signals. */
public final class MinecraftAntiCheatPlugin extends JavaPlugin {
    private DetectionEngine detectionEngine;
    private MovementDetector movementDetector;
    private ReachDetector reachDetector;
    private BehaviorPatternDetector behaviorPatternDetector;
    private PendingAlertQueue pendingAlertQueue;
    private AiCore aiCore;
    private AiChatListener aiChatListener;
    private CitizensNpcManager npcManager;
    private AdminCommand adminCommand;

    @Override
    public void onEnable() {
        getConfig().addDefault("trusted-player-names", java.util.List.of("OskarTillmann"));
        getConfig().addDefault("trusted-player-uuids", java.util.List.of());
        getConfig().addDefault("anti-cheat.movement.max-horizontal-speed", 0.36);
        getConfig().addDefault("anti-cheat.movement.max-vertical-rise", 0.65);
        getConfig().addDefault("anti-cheat.movement.required-samples", 3);
        getConfig().addDefault("anti-cheat.reach.allowed-distance", 3.25);
        getConfig().addDefault("anti-cheat.reach.required-outliers", 3);
        getConfig().addDefault("anti-cheat.minimum-tps", 17.0);
        getConfig().options().copyDefaults(true);
        saveConfig();

        this.detectionEngine = new DetectionEngine(false);
        this.pendingAlertQueue = new PendingAlertQueue(this);
        getServer().getPluginManager().registerEvents(pendingAlertQueue, this);
        this.movementDetector = new MovementDetector(
                getConfig().getDouble("anti-cheat.movement.max-horizontal-speed", 0.36),
                getConfig().getDouble("anti-cheat.movement.max-vertical-rise", 0.65),
                getConfig().getInt("anti-cheat.movement.required-samples", 3));
        this.reachDetector = new ReachDetector(
                getConfig().getInt("anti-cheat.reach.required-outliers", 3));
        this.behaviorPatternDetector = new BehaviorPatternDetector();
        this.aiCore = new AiCore(detectionEngine);
        this.aiChatListener = new AiChatListener(this, aiCore);
        getServer().getPluginManager().registerEvents(aiChatListener, this);
        getServer().getPluginManager().registerEvents(
                new SuspicionListener(this, detectionEngine, movementDetector, aiCore, pendingAlertQueue), this);
        getServer().getPluginManager().registerEvents(
                new CombatSuspicionListener(this, detectionEngine, reachDetector, pendingAlertQueue), this);
        getServer().getPluginManager().registerEvents(
                new BehaviorSuspicionListener(this, detectionEngine, behaviorPatternDetector, pendingAlertQueue), this);
        this.adminCommand = new AdminCommand(this, detectionEngine);
        getServer().getPluginManager().registerEvents(adminCommand, this);
        if (getCommand("mca") != null) {
            getCommand("mca").setExecutor(adminCommand);
            getCommand("mca").setTabCompleter(adminCommand);
        }

        getLogger().info("Offline Minecraft-AntiCheat enabled: no API key, external AI API, or API charges.");
        getLogger().info("AI chat profiles initialized: " + aiCore.getBotProfiles().size());
        getLogger().info("Movement, reach, arm-swing rate, multi-target combat and underfoot placement monitoring enabled.");
        getLogger().info("Anti-cheat thresholds loaded from config.yml; automatic bans remain disabled.");
        getLogger().info("Admin commands available: /mca status, /mca alerts, /mca vanish, /mca ban, /mca unban.");
        if (getServer().getPluginManager().isPluginEnabled("Citizens")) {
            try {
                this.npcManager = new CitizensNpcManager(this, aiCore, aiChatListener);
                getLogger().info("Citizens NPC integration enabled for all five AI profiles.");
            } catch (RuntimeException exception) {
                getLogger().severe("Could not initialize Citizens NPCs: " + exception.getMessage());
            }
        } else {
            getLogger().warning("Citizens is not installed. AI profiles remain chat-only; install a compatible Citizens build to spawn NPCs.");
        }
        getLogger().info("The five configured RechnerBot identities are excluded from movement suspicion checks; admins can still ban them manually.");
        getLogger().info("NPCs do not have OP, vanish, ban, or autonomous moderation powers.");
    }

    @Override
    public void onDisable() {
        if (npcManager != null) npcManager.save();
        if (adminCommand != null) adminCommand.restoreAll();
        if (aiChatListener != null) aiChatListener.shutdown();
    }

    public DetectionEngine getDetectionEngine() { return detectionEngine; }
    public MovementDetector getMovementDetector() { return movementDetector; }
    public ReachDetector getReachDetector() { return reachDetector; }
    public BehaviorPatternDetector getBehaviorPatternDetector() { return behaviorPatternDetector; }
    public PendingAlertQueue getPendingAlertQueue() { return pendingAlertQueue; }
    public AiCore getAiCore() { return aiCore; }
}
