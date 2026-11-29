package de.tillbot.anticheat.ai;

import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

/** Offline-only bot chat. No external API, key, network call, or usage charge. */
public final class AiChatListener implements Listener {
    private static final long RESPONSE_COOLDOWN_MILLIS = 1500L;
    private static final long FOLLOW_UP_WINDOW_MILLIS = 45_000L;
    private final JavaPlugin plugin;
    private final AiCore aiCore;
    private final BasicChatResponder responder = new BasicChatResponder();
    private final ConversationMemory conversations = new ConversationMemory();
    private final Map<UUID, Long> lastResponseAt = new ConcurrentHashMap<>();
    private final ExecutorService replyExecutor = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "MinecraftAntiCheat-OfflineChat");
        thread.setDaemon(true);
        return thread;
    });

    public AiChatListener(JavaPlugin plugin, AiCore aiCore) {
        this.plugin = plugin;
        this.aiCore = aiCore;
    }

    public void startConversation(Player player, AiBotProfile bot) {
        conversations.startConversation(player.getUniqueId(), bot.getId(), System.currentTimeMillis());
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

        UUID senderId = sender.getUniqueId();
        AtomicBoolean allowed = new AtomicBoolean(false);
        lastResponseAt.compute(senderId, (id, previous) -> {
            if (previous == null || now - previous >= RESPONSE_COOLDOWN_MILLIS) {
                allowed.set(true);
                return now;
            }
            return previous;
        });
        if (!allowed.get()) return;

        AiBotProfile selectedBot = bot;
        String cleanPrompt = prompt;
        ChatMessage message = new ChatMessage(senderId, sender.getName(), cleanPrompt, Instant.now());
        ConversationMemory.Context context = conversations.addUserMessage(senderId, selectedBot.getId(), cleanPrompt, now);
        java.util.List<String> history = context.getRecentMessages();
        replyExecutor.submit(() -> {
            String reply = responder.createReply(selectedBot, aiCore.understandChat(message), cleanPrompt, history);
            conversations.addBotReply(senderId, reply, System.currentTimeMillis());
            String botName = selectedBot.getDisplayName();
            if (!plugin.isEnabled()) return;
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (!plugin.isEnabled() || !sender.isOnline()) return;
                // Keep addressed bot conversations private; never broadcast a player's chat context.
                sender.sendMessage("[" + botName + "] " + reply);
            });
        });
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID playerId = event.getPlayer().getUniqueId();
        conversations.forget(playerId);
        lastResponseAt.remove(playerId);
    }

    public void shutdown() { replyExecutor.shutdownNow(); }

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
        if (value.length() >= name.length() && value.regionMatches(true, 0, name, 0, name.length())) value = value.substring(name.length());
        return value.replaceFirst("^[\\s:,-]+", "").trim();
    }

    private AiBotProfile findBot(String id) {
        for (AiBotProfile profile : aiCore.getBotProfiles()) if (profile.getId().equals(id)) return profile;
        return null;
    }
}