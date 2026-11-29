package de.tillbot.anticheat;

import de.tillbot.anticheat.ai.AiCore;
import de.tillbot.anticheat.core.DetectionEngine;
import de.tillbot.anticheat.core.MovementDetector;
import de.tillbot.anticheat.core.ReachDetector;
import org.bukkit.plugin.java.JavaPlugin;

/** Paper plugin entry point; server event adapters are still to be implemented. */
public final class MinecraftAntiCheatPlugin extends JavaPlugin {
    private DetectionEngine detectionEngine;
    private MovementDetector movementDetector;
    private ReachDetector reachDetector;
    private AiCore aiCore;

    @Override
    public void onEnable() {
        this.detectionEngine = new DetectionEngine(false);
        this.movementDetector = new MovementDetector(0.75, 0.65, 3);
        this.reachDetector = new ReachDetector(3);
        this.aiCore = new AiCore(detectionEngine);

        getLogger().info("Minecraft-AntiCheat core enabled for Paper 26.3.");
        getLogger().info("AI foundation initialized with " + aiCore.getBotProfiles().size() + " bot profiles.");
        getLogger().info("Chat intent fallback and evidence scoring are available to adapters; no live chat listener, bot entities, OP mode, vanish, or ban commands are active yet.");
    }

    public DetectionEngine getDetectionEngine() { return detectionEngine; }
    public MovementDetector getMovementDetector() { return movementDetector; }
    public ReachDetector getReachDetector() { return reachDetector; }
    public AiCore getAiCore() { return aiCore; }
}