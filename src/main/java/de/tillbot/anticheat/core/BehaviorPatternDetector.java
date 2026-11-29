package de.tillbot.anticheat.core;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Conservative time-window heuristics for behavior patterns exposed by Bukkit events.
 * These are indicators for manual review, not proof of cheating.
 */
public final class BehaviorPatternDetector {
    private static final Duration WINDOW = Duration.ofSeconds(2);
    private static final Duration BLOCK_WINDOW = Duration.ofSeconds(1);
    private final Map<UUID, Deque<Instant>> swings = new HashMap<>();
    private final Map<UUID, Deque<Hit>> hits = new HashMap<>();
    private final Map<UUID, Deque<Instant>> underfootPlacements = new HashMap<>();
    private final Map<UUID, Deque<Instant>> blockPlacements = new HashMap<>();
    private final Map<UUID, Deque<Instant>> blockBreaks = new HashMap<>();

    public synchronized Optional<DetectionSignal> observeSwing(UUID playerId, Instant at) {
        Deque<Instant> events = swings.computeIfAbsent(playerId, ignored -> new ArrayDeque<>());
        prune(events, at);
        events.addLast(at);
        // Sustained very high swing rate; normal high-CPS play can still overlap.
        if (events.size() >= 28) {
            events.clear();
            return Optional.of(new DetectionSignal(DetectionSignal.Type.AUTOCLICKER,
                    45.0, 0.65, "Sehr hohe Anzahl von Armschwüngen in kurzem Zeitfenster; Klickmuster manuell prüfen.", at));
        }
        return Optional.empty();
    }

    public synchronized Optional<DetectionSignal> observeHit(UUID attackerId, UUID targetId, Instant at) {
        Deque<Hit> events = hits.computeIfAbsent(attackerId, ignored -> new ArrayDeque<>());
        pruneHits(events, at);
        events.addLast(new Hit(targetId, at));
        Set<UUID> targets = new HashSet<>();
        for (Hit hit : events) targets.add(hit.targetId);
        if (events.size() >= 7 && targets.size() >= 4) {
            events.clear();
            return Optional.of(new DetectionSignal(DetectionSignal.Type.KILLAURA,
                    50.0, 0.55, "Sehr schneller Wechsel zwischen mehreren PvP-Zielen; Kampfverlauf manuell prüfen.", at));
        }
        return Optional.empty();
    }

    public synchronized Optional<DetectionSignal> observeUnderfootPlacement(UUID playerId, Instant at) {
        Deque<Instant> events = underfootPlacements.computeIfAbsent(playerId, ignored -> new ArrayDeque<>());
        prune(events, at);
        events.addLast(at);
        if (events.size() >= 4) {
            events.clear();
            return Optional.of(new DetectionSignal(DetectionSignal.Type.SCAFFOLD,
                    45.0, 0.50, "Mehrere Blöcke direkt unter dem Spieler in kurzer Folge platziert; Bauaktion prüfen.", at));
        }
        return Optional.empty();
    }

    public synchronized Optional<DetectionSignal> observeBlockPlace(UUID playerId, Instant at) {
        Deque<Instant> events = blockPlacements.computeIfAbsent(playerId, ignored -> new ArrayDeque<>());
        prune(events, at, BLOCK_WINDOW);
        events.addLast(at);
        if (events.size() >= 14) {
            events.clear();
            return Optional.of(new DetectionSignal(DetectionSignal.Type.FAST_PLACE, 40.0, 0.45, "Ungewöhnlich viele Blockplatzierungen innerhalb einer Sekunde; Spielkontext prüfen.", at));
        }
        return Optional.empty();
    }

    public synchronized Optional<DetectionSignal> observeBlockBreak(UUID playerId, Instant at) {
        Deque<Instant> events = blockBreaks.computeIfAbsent(playerId, ignored -> new ArrayDeque<>());
        prune(events, at, BLOCK_WINDOW);
        events.addLast(at);
        if (events.size() >= 12) {
            events.clear();
            return Optional.of(new DetectionSignal(DetectionSignal.Type.FAST_BREAK, 45.0, 0.45, "Ungewöhnlich viele Blockabbauten innerhalb einer Sekunde; Werkzeug und Effekte prüfen.", at));
        }
        return Optional.empty();
    }

    public synchronized void forget(UUID playerId) {
        swings.remove(playerId);
        hits.remove(playerId);
        underfootPlacements.remove(playerId);
        blockPlacements.remove(playerId);
        blockBreaks.remove(playerId);
    }

    private static void prune(Deque<Instant> events, Instant now) {
        prune(events, now, WINDOW);
    }

    private static void prune(Deque<Instant> events, Instant now, Duration window) {
        while (!events.isEmpty() && (now.isBefore(events.peekFirst())
                || Duration.between(events.peekFirst(), now).compareTo(window) > 0)) {
            events.removeFirst();
        }
    }

    private static void pruneHits(Deque<Hit> events, Instant now) {
        while (!events.isEmpty() && (now.isBefore(events.peekFirst().at)
                || Duration.between(events.peekFirst().at, now).compareTo(WINDOW) > 0)) {
            events.removeFirst();
        }
    }

    private static final class Hit {
        private final UUID targetId;
        private final Instant at;
        private Hit(UUID targetId, Instant at) {
            this.targetId = targetId;
            this.at = at;
        }
    }
}
