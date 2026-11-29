package de.tillbot.anticheat.ai;

import de.tillbot.anticheat.core.DetectionEngine;
import de.tillbot.anticheat.core.DetectionResult;
import de.tillbot.anticheat.core.DetectionSignal;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** Shared foundation for chat intent routing and evidence-based player review. */
public final class AiCore {
    private final ChatInterpreter chatInterpreter;
    private final DetectionEngine detectionEngine;
    private final List<AiBotProfile> botProfiles;

    public AiCore(DetectionEngine detectionEngine) {
        if (detectionEngine == null) throw new IllegalArgumentException("detectionEngine is required");
        this.detectionEngine = detectionEngine;
        this.chatInterpreter = new BasicChatInterpreter();
        this.botProfiles = Collections.unmodifiableList(Arrays.asList(
                new AiBotProfile("ai-01", "RechnerBot-01", "freundlich und hilfsbereit"),
                new AiBotProfile("ai-02", "RechnerBot-02", "ruhig und sachlich"),
                new AiBotProfile("ai-03", "RechnerBot-03", "neugierig und aufmerksam"),
                new AiBotProfile("ai-04", "RechnerBot-04", "humorvoll und respektvoll"),
                new AiBotProfile("ai-05", "RechnerBot-05", "technikbegeistert und hilfsbereit")
        ));
    }

    public ChatIntent understandChat(ChatMessage message) {
        return chatInterpreter.understand(message);
    }

    /** Adds one server-validated anti-cheat observation and returns a review recommendation. */
    public DetectionResult assessPlayer(UUID playerId, DetectionSignal signal, Instant now) {
        return detectionEngine.evaluate(playerId, signal, now);
    }

    public List<AiBotProfile> getBotProfiles() { return botProfiles; }
}