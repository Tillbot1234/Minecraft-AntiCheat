package de.tillbot.anticheat.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

/** Persists owner alerts while OskarTillmann is offline and delivers them on next join. */
public final class PendingAlertQueue implements Listener {
    private static final String OWNER = "OskarTillmann";
    private final JavaPlugin plugin;
    private final Path file;

    public PendingAlertQueue(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = plugin.getDataFolder().toPath().resolve("pending-alerts.txt");
        try {
            Files.createDirectories(file.getParent());
            if (Files.notExists(file)) Files.createFile(file);
        } catch (IOException exception) {
            plugin.getLogger().severe("Could not initialize pending alert queue: " + exception.getMessage());
        }
    }

    /** Sends the alert immediately or stores it durably until the owner next joins. */
    public synchronized void notifyOwner(String message) {
        Player owner = Bukkit.getPlayerExact(OWNER);
        if (owner != null) {
            owner.sendMessage("§c" + message);
            return;
        }
        try {
            Files.createDirectories(file.getParent());
            String encoded = Base64.getEncoder().encodeToString(message.getBytes(StandardCharsets.UTF_8));
            List<String> existing = Files.exists(file)
                    ? Files.readAllLines(file, StandardCharsets.UTF_8) : new ArrayList<>();
            existing.add(encoded);
            replaceAtomically(String.join(System.lineSeparator(), existing)
                    + System.lineSeparator());
        } catch (IOException exception) {
            plugin.getLogger().severe("Could not persist an owner alert: " + exception.getMessage());
        }
    }

    /** Writes a complete replacement before swapping it into place to avoid partial queue files. */
    private void replaceAtomically(String content) throws IOException {
        Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
        Files.writeString(temporary, content, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
        try {
            Files.move(temporary, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                    java.nio.file.StandardCopyOption.ATOMIC_MOVE);
        } catch (java.nio.file.AtomicMoveNotSupportedException exception) {
            Files.move(temporary, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
    }

    @EventHandler
    public synchronized void onOwnerJoin(PlayerJoinEvent event) {
        if (!event.getPlayer().getName().equalsIgnoreCase(OWNER) || Files.notExists(file)) return;
        try {
            List<String> encodedLines = Files.readAllLines(file, StandardCharsets.UTF_8);
            List<String> validLines = new ArrayList<>();
            for (String line : encodedLines) {
                if (line.isBlank()) continue;
                try {
                    validLines.add(new String(Base64.getDecoder().decode(line), StandardCharsets.UTF_8));
                } catch (IllegalArgumentException exception) {
                    plugin.getLogger().warning("Skipping a malformed pending alert entry.");
                }
            }
            if (validLines.isEmpty()) {
                replaceAtomically("");
                return;
            }
            event.getPlayer().sendMessage("§6[AntiCheat] §eDu hast " + validLines.size()
                    + " gespeicherte Verdachtsmeldung(en):");
            for (String message : validLines) event.getPlayer().sendMessage("§c" + message);
            Files.writeString(file, "", StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException exception) {
            plugin.getLogger().severe("Could not deliver pending alerts: " + exception.getMessage());
        }
    }
}
