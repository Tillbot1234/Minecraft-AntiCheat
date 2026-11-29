package de.tillbot.anticheat.ai;

import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.java.JavaPlugin;

/** Handles direct bot mentions and short, player-specific follow-up conversations. */
public final class AiChatListener implements Listener {
    private static final long RESPONSE_COOLDOWN_MILLIS = 1500L;
    private static final long FOLLOW_UP_WINDOW_MILLIS = 45_000L;
    private final JavaPlugin plugin;
    private final AiCore aiCore;
    private final BasicChatResponder responder = new BasicChatResponder();
    private final ConversationMemory conversations = new ConversationMemory();
    private final Map<UUID, Long> lastResponseAt = new ConcurrentHashMap<>();

    public AiChatListener(JavaPlugin plugin, AiCore aiCore) {
        this.plugin = plugin;
        this.aiCore = aiCore;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        String raw = event.getMessage();
        if (raw == null || raw.trim().isEmpty() || raw.length() > 512) return;
        Player sender = event.getPlayer();
        long now = System.currentTimeMillis();
        AiBotProfile bot = findAddressedBot(raw);
        String prompt = raw;
        if (bot != null) {
            prompt = removeBotAddress(raw, bot.getDisplayName());
            if (prompt.isEmpty()) return;
        } else {
            ConversationMemory.Context previous = conversations.get(sender.getUniqueId());
            if (previous == null || now - previous.getLastInteractionAt() > FOLLOW_UP_WINDOW_MILLIS) return;
            bot = findBot(previous.getBotId());
            if (bot == null) return;
        }

        final AiBotProfile selectedBot = bot;
        final String cleanPrompt = prompt;
        final UUID senderId = sender.getUniqueId();
        final long previous = lastResponseAt.getOrDefault(senderId, 0L);
        if (now - previous < RESPONSE_COOLDOWN_MILLIS) return;
        lastResponseAt.put(senderId, now);

        ChatMessage message = new ChatMessage(senderId, sender.getName(), cleanPrompt, Instant.now());
        ChatIntent intent = aiCore.understandChat(message);
        ConversationMemory.Context context = conversations.addUserMessage(senderId, selectedBot.getId(), cleanPrompt, now);
        String reply = responder.createReply(selectedBot, intent, cleanPrompt, context.getRecentMessages());
        conversations.addBotReply(senderId, reply, System.currentTimeMillis());
        String botName = selectedBot.getDisplayName();
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (sender.isOnline()) Bukkit.broadcastMessage("[" + botName + "] " + reply);
        });
    }

    private AiBotProfile findAddressedBot(String raw) {
        String lower = raw.toLowerCase(Locale.ROOT).trim();
        for (AiBotProfile profile : aiCore.getBotProfiles()) {
            String name = profile.getDisplayName().toLowerCase(Locale.ROOT);
            if (lower.startsWith(name + " ") || lower.startsWith(name + ":") || lower.startsWith("@" + name)) return profile;
        }
        return null;
    }

    private String removeBotAddress(String raw, String name) {
        String value = raw.trim();
        if (value.startsWith("@")) value = value.substring(1);
        if (value.length() >= name.length() && value.regionMatches(true, 0, name, 0, name.length())) {
            value = value.substring(name.length());
        }
        return value.replaceFirst("^[\\s:,-]+", "").trim();
    }

    private AiBotProfile findBot(String id) {
        for (AiBotProfile profile : aiCore.getBotProfiles()) if (profile.getId().equals(id)) return profile;
        return null;
    }
}