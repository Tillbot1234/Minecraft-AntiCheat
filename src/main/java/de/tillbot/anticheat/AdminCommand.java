package de.tillbot.anticheat;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import de.tillbot.anticheat.core.DetectionEngine;
import de.tillbot.anticheat.core.DetectionResult;
import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

/** Explicit admin-only moderation tools. AI profiles never invoke these commands. */
public final class AdminCommand implements CommandExecutor, TabCompleter, Listener {
    private final JavaPlugin plugin;
    private final DetectionEngine detectionEngine;
    private final Set<UUID> vanished = new HashSet<>();

    public AdminCommand(JavaPlugin plugin, DetectionEngine detectionEngine) {
        this.plugin = plugin;
        this.detectionEngine = detectionEngine;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sender.sendMessage("§6/mca status | alerts | vanish | ban <Spieler> <Grund> | unban <Spieler>");
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "status" -> {
                if (!sender.hasPermission("anticheat.bot.admin")) return noPermission(sender);
                sender.sendMessage("§aMinecraftAntiCheat aktiv. §fVanish-Spieler: " + vanished.size()
                        + " | Auto-Banns: deaktiviert | Reach-Prüfung: aktiv");
                return true;
            }
            case "alerts" -> {
                if (!sender.hasPermission("anticheat.bot.admin")) return noPermission(sender);
                java.util.List<DetectionResult> results = detectionEngine.getActiveResults();
                if (results.isEmpty()) {
                    sender.sendMessage("§aAktuell liegen keine aktiven Verdachtsbewertungen vor.");
                    return true;
                }
                sender.sendMessage("§6[AntiCheat] Verdachtsübersicht (höchster Score zuerst):");
                for (DetectionResult result : results) {
                    String playerName = Bukkit.getOfflinePlayer(result.getPlayerId()).getName();
                    if (playerName == null || playerName.isBlank()) playerName = result.getPlayerId().toString();
                    String types = result.getSignalTypes().stream()
                            .map(Enum::name).sorted().collect(java.util.stream.Collectors.joining(", "));
                    sender.sendMessage("§e" + playerName + " §7— §c"
                            + Math.round(result.getSuspicionScore()) + "/100 §7— "
                            + result.getEvidenceCount() + " Belege §7— " + types);
                }
                sender.sendMessage("§7Nur Hinweise zur manuellen Prüfung; es werden keine Spieler automatisch bestraft.");
                return true;
            }
            case "vanish" -> {
                if (!sender.hasPermission("anticheat.bot.vanish")) return noPermission(sender);
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Dieser Befehl ist nur im Spiel verfügbar.");
                    return true;
                }
                toggleVanish(player);
                return true;
            }
            case "ban" -> {
                if (!sender.hasPermission("anticheat.bot.ban")) return noPermission(sender);
                if (args.length < 3) {
                    sender.sendMessage("§cVerwendung: /mca ban <Spieler> <Grund>");
                    return true;
                }
                String targetName = args[1];
                String reason = String.join(" ", java.util.Arrays.copyOfRange(args, 2, args.length));
                Bukkit.getBanList(BanList.Type.NAME).addBan(targetName, reason, null, sender.getName());
                Player target = Bukkit.getPlayerExact(targetName);
                if (target != null) target.kickPlayer("§cDu wurdest gebannt. Grund: " + reason);
                sender.sendMessage("§a" + targetName + " wurde gebannt. (Manuelle Admin-Aktion)");
                return true;
            }
            case "unban" -> {
                if (!sender.hasPermission("anticheat.bot.ban")) return noPermission(sender);
                if (args.length != 2) {
                    sender.sendMessage("§cVerwendung: /mca unban <Spieler>");
                    return true;
                }
                Bukkit.getBanList(BanList.Type.NAME).pardon(args[1]);
                sender.sendMessage("§aBann für " + args[1] + " aufgehoben.");
                return true;
            }
            default -> {
                sender.sendMessage("§cUnbekannter Unterbefehl. Nutze /mca help.");
                return true;
            }
        }
    }

    private void toggleVanish(Player player) {
        UUID id = player.getUniqueId();
        if (vanished.remove(id)) {
            for (Player viewer : Bukkit.getOnlinePlayers()) viewer.showPlayer(plugin, player);
            player.sendMessage("§aVanish deaktiviert.");
        } else {
            vanished.add(id);
            for (Player viewer : Bukkit.getOnlinePlayers()) {
                if (!viewer.equals(player) && !viewer.hasPermission("anticheat.bot.admin")) {
                    viewer.hidePlayer(plugin, player);
                }
            }
            player.sendMessage("§aVanish aktiviert. Andere Admins können dich weiterhin sehen.");
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player joining = event.getPlayer();
        for (UUID id : vanished) {
            Player hidden = Bukkit.getPlayer(id);
            if (hidden != null && !joining.equals(hidden) && !joining.hasPermission("anticheat.bot.admin")) {
                joining.hidePlayer(plugin, hidden);
            }
        }
    }

    public void restoreAll() {
        for (UUID id : vanished) {
            Player hidden = Bukkit.getPlayer(id);
            if (hidden != null) for (Player viewer : Bukkit.getOnlinePlayers()) viewer.showPlayer(plugin, hidden);
        }
        vanished.clear();
    }

    private boolean noPermission(CommandSender sender) {
        sender.sendMessage("§cDafür hast du keine Berechtigung.");
        return true;
    }

    @Override
    public java.util.List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            java.util.List<String> suggestions = new java.util.ArrayList<>();
            if (sender.hasPermission("anticheat.bot.admin")) {
                suggestions.add("status");
                suggestions.add("alerts");
                suggestions.add("help");
            }
            if (sender.hasPermission("anticheat.bot.vanish")) suggestions.add("vanish");
            if (sender.hasPermission("anticheat.bot.admin")
                    && sender.hasPermission("anticheat.bot.ban")) {
                suggestions.add("ban");
                suggestions.add("unban");
            }
            return suggestions.stream()
                    .filter(value -> value.startsWith(args[0].toLowerCase(java.util.Locale.ROOT)))
                    .toList();
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("ban")
                || args[0].equalsIgnoreCase("unban"))
                && sender.hasPermission("anticheat.bot.admin")
                && sender.hasPermission("anticheat.bot.ban")) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase(java.util.Locale.ROOT)
                            .startsWith(args[1].toLowerCase(java.util.Locale.ROOT)))
                    .sorted()
                    .toList();
        }
        return java.util.Collections.emptyList();
    }
}
