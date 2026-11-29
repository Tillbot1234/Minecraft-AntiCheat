package de.tillbot.anticheat.ai;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Small bounded, per-player conversation context; no chat history is written to disk. */
public final class ConversationMemory {
    private static final int MAX_MESSAGES = 8;
    private final Map<UUID, Context> contexts = new ConcurrentHashMap<>();

    public Context get(UUID playerId) { return contexts.get(playerId); }

    /** Drops transient chat state when a player leaves the server. */
    public void forget(UUID playerId) { contexts.remove(playerId); }

    public void startConversation(UUID playerId, String botId, long now) {
        contexts.put(playerId, new Context(botId, now, new ArrayDeque<>()));
    }

    public Context addUserMessage(UUID playerId, String botId, String message, long now) {
        return contexts.compute(playerId, (id, old) -> {
            Deque<String> lines = old == null || !old.botId.equals(botId)
                    ? new ArrayDeque<>() : new ArrayDeque<>(old.recentMessages);
            lines.addLast("Spieler: " + message);
            while (lines.size() > MAX_MESSAGES) lines.removeFirst();
            return new Context(botId, now, lines);
        });
    }

    public void addBotReply(UUID playerId, String reply, long now) {
        contexts.computeIfPresent(playerId, (id, old) -> {
            Deque<String> lines = new ArrayDeque<>(old.recentMessages);
            lines.addLast("Bot: " + reply);
            while (lines.size() > MAX_MESSAGES) lines.removeFirst();
            return new Context(old.botId, now, lines);
        });
    }

    public static final class Context {
        private final String botId;
        private final long lastInteractionAt;
        private final Deque<String> recentMessages;
        private Context(String botId, long lastInteractionAt, Deque<String> recentMessages) {
            this.botId = botId;
            this.lastInteractionAt = lastInteractionAt;
            this.recentMessages = new ArrayDeque<>(recentMessages);
        }
        public String getBotId() { return botId; }
        public long getLastInteractionAt() { return lastInteractionAt; }
        public List<String> getRecentMessages() { return new ArrayList<>(recentMessages); }
    }
}