package de.tillbot.anticheat;

import de.tillbot.anticheat.ai.AiChatListener;
import de.tillbot.anticheat.ai.AiCore;
import de.tillbot.anticheat.ai.OpenAiResponsesClient;
import de.tillbot.anticheat.core.DetectionEngine;
import de.tillbot.anticheat.core.MovementDetector;
import de.tillbot.anticheat.core.ReachDetector;
import org.bukkit.plugin.java.JavaPlugin;

/** Paper plugin entry point with asynchronous AI chat integration. */
public final class MinecraftAntiCheatPlugin extends JavaPlugin {
    private DetectionEngine detectionEngine;
    private MovementDetector movementDetector;
    private ReachDetector reachDetector;
    private AiCore aiCore;
    private AiChatListener aiChatListener;

    @Override
    public void onEnable() {
        this.detectionEngine = new DetectionEngine(false);
        this.movementDetector = new MovementDetector(0.75, 0.65, 3);
        this.reachDetector = new ReachDetector(3);
        this.aiCore = new AiCore(detectionEngine);
        OpenAiResponsesClient languageModel = OpenAiResponsesClient.fromEnvironment();
        this.aiChatListener = new AiChatListener(this, aiCore, languageModel);
        getServer().getPluginManager().registerEvents(aiChatListener, this);

        getLogger().info("Minecraft-AntiCheat core enabled for Paper 26.3.");
        getLogger().info("AI foundation initialized with " + aiCore.getBotProfiles().size() + " bot profiles.");
        getLogger().info("Chat listener registered; mention a bot by name to start a conversation.");
        if (languageModel.isConfigured()) {
            getLogger().info("OpenAI Responses API configured; chat requests run asynchronously.");
        } else {
            getLogger().warning("OPENAI_API_KEY is not set. Chat uses the offline fallback until a server environment secret is configured.");
        }
        getLogger().info("No bot entities, OP mode, vanish, ban commands, or live anti-cheat event adapters are active.");
    }

    @Override
    public void onDisable() {
        if (aiChatListener != null) aiChatListener.shutdown();
    }

    public DetectionEngine getDetectionEngine() { return detectionEngine; }
    public MovementDetector getMovementDetector() { return movementDetector; }
    public ReachDetector getReachDetector() { return reachDetector; }
    public AiCore getAiCore() { return aiCore; }
}