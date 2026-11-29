package de.tillbot.anticheat;

import de.tillbot.anticheat.ai.AiChatListener;
import de.tillbot.anticheat.ai.AiCore;
import de.tillbot.anticheat.ai.CitizensNpcManager;
import de.tillbot.anticheat.ai.OpenAiResponsesClient;
import de.tillbot.anticheat.core.DetectionEngine;
import de.tillbot.anticheat.core.MovementDetector;
import de.tillbot.anticheat.core.ReachDetector;
import org.bukkit.plugin.java.JavaPlugin;

/** Paper plugin entry point with asynchronous AI chat and optional Citizens NPC integration. */
public final class MinecraftAntiCheatPlugin extends JavaPlugin {
    private DetectionEngine detectionEngine;
    private MovementDetector movementDetector;
    private ReachDetector reachDetector;
    private AiCore aiCore;
    private AiChatListener aiChatListener;
    private CitizensNpcManager npcManager;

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
        getLogger().info("NPCs are not real player clients and do not have OP, vanish, ban, or autonomous gameplay powers.");
    }

    @Override
    public void onDisable() {
        if (npcManager != null) npcManager.save();
        if (aiChatListener != null) aiChatListener.shutdown();
    }

    public DetectionEngine getDetectionEngine() { return detectionEngine; }
    public MovementDetector getMovementDetector() { return movementDetector; }
    public ReachDetector getReachDetector() { return reachDetector; }
    public AiCore getAiCore() { return aiCore; }
}