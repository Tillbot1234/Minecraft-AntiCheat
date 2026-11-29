package de.tillbot.anticheat.ai;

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

/**
 * Bridges public player chat to the AI core. A bot answers only when directly
 * addressed by its configured name, preventing five bots from spamming every chat line.
 */
public final class AiChatListener implements Listener {
    private static final long RESPONSE_COOLDOWN_MILLIS = 2000L;
    private final JavaPlugin plugin;
    private final AiCore aiCore;
    private final BasicChatResponder responder = new BasicChatResponder();
    private final Map<UUID, Long> lastResponseAt = new ConcurrentHashMap<>();

    public AiChatListener(JavaPlugin plugin, AiCore aiCore) {
        this.plugin = plugin;
        this.aiCore = aiCore;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        String raw = event.getMessage();
        String lower = raw.toLowerCase(Locale.ROOT).trim();
        AiBotProfile addressedBot = null;
        String botPrompt = null;
        for (AiBotProfile profile : aiCore.getBotProfiles()) {
            String prefix = profile.getDisplayName().toLowerCase(Locale.ROOT);
            if (lower.equals(prefix) || lower.startsWith(prefix + " ") || lower.startsWith(prefix + ":")) {
                addressedBot = profile;
                botPrompt = raw.substring(profile.getDisplayName().length()).replaceFirst("^[\\s:,-]+", "").trim();
                break;
            }
        }
        if (addressedBot == null || botPrompt == null || botPrompt.isEmpty() || botPrompt.length() > 512) {
            return;
        }

        Player sender = event.getPlayer();
        long now = System.currentTimeMillis();
        Long previous = lastResponseAt.put(sender.getUniqueId(), now);
        if (previous != null && now - previous < RESPONSE_COOLDOWN_MILLIS) {
            lastResponseAt.put(sender.getUniqueId(), previous);
            return;
        }

        ChatMessage message = new ChatMessage(sender.getUniqueId(), sender.getName(), botPrompt,
                java.time.Instant.now());
        ChatIntent intent = aiCore.understandChat(message);
        String reply = responder.createReply(addressedBot, intent, botPrompt);
        String botName = addressedBot.getDisplayName();
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (sender.isOnline()) {
                Bukkit.broadcastMessage("[" + botName + "] " + reply);
            }
        });
    }
}