package de.tillbot.anticheat;

import de.tillbot.anticheat.ai.AiChatListener;
import de.tillbot.anticheat.ai.AiCore;
import de.tillbot.anticheat.core.DetectionEngine;
import de.tillbot.anticheat.core.MovementDetector;
import de.tillbot.anticheat.core.ReachDetector;
import org.bukkit.plugin.java.JavaPlugin;

/** Paper plugin entry point with a directly-addressed public-chat adapter. */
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

        getServer().getPluginManager().registerEvents(new AiChatListener(this, aiCore), this);

        getLogger().info("Minecraft-AntiCheat core enabled for Paper 26.3.");
        getLogger().info("AI foundation initialized with " + aiCore.getBotProfiles().size() + " bot profiles.");
        getLogger().info("Public chat listener registered. Address a bot by name, e.g. 'RechnerBot-01 Hallo'.");
        getLogger().info("Chat replies currently use a simple offline intent fallback, not an external LLM. No bot entities, OP mode, vanish, or ban commands are active.");
    }

    public DetectionEngine getDetectionEngine() { return detectionEngine; }
    public MovementDetector getMovementDetector() { return movementDetector; }
    public ReachDetector getReachDetector() { return reachDetector; }
    public AiCore getAiCore() { return aiCore; }
}