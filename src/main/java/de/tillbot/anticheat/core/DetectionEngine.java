package de.tillbot.anticheat.core;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.UUID;

/**
 * Scores validated server-side evidence and recommends review actions.
 * It never kicks or bans a player.
 */
public final class DetectionEngine {
    private static final double MAX_POINTS_PER_SIGNAL = 25.0;
    private static final double ALERT_THRESHOLD = 20.0;
    private static final double REVIEW_THRESHOLD = 45.0;
    private static final double BAN_THRESHOLD = 85.0;
    private static final int MIN_EVIDENCE_FOR_REVIEW = 3;
    private static final int MIN_EVIDENCE_FOR_BAN = 5;
    private static final Duration SAME_TYPE_COOLDOWN = Duration.ofSeconds(2);
    private static final Duration EVIDENCE_WINDOW = Duration.ofMinutes(5);

    private final Map<UUID, PlayerState> players = new HashMap<>();
    private final boolean automaticBansEnabled;

    /** Automatic bans default to disabled. */
    public DetectionEngine() { this(false); }

    public DetectionEngine(boolean automaticBansEnabled) {
        this.automaticBansEnabled = automaticBansEnabled;
    }

    public synchronized DetectionResult evaluate(UUID playerId, DetectionSignal signal, Instant now) {
        if (playerId == null || signal == null || now == null) {
            throw new IllegalArgumentException("playerId, signal and now are required");
        }

        PlayerState state = players.computeIfAbsent(playerId, ignored -> new PlayerState());
        decay(state, now);

        Instant previousOfType = state.lastSignalByType.get(signal.getType());
        if (previousOfType != null && !now.isBefore(previousOfType)
                && Duration.between(previousOfType, now).compareTo(SAME_TYPE_COOLDOWN) < 0) {
            return result(playerId, state, DetectionResult.Action.NONE,
                    "Gleichartige Hinweise werden kurz zusammengefasst, um Alarm-Spam zu vermeiden.");
        }

        double points = Math.min(MAX_POINTS_PER_SIGNAL, signal.getSeverity() * signal.getConfidence());
        state.score = Math.min(100.0, state.score + points);
        state.evidenceCount++;
        state.signalTypes.add(signal.getType());
        state.lastSignalByType.put(signal.getType(), now);
        state.lastUpdated = now;
        state.lastDecayAt = now;
        state.lastDescription = signal.getDescription();

        DetectionResult.Action action = DetectionResult.Action.NONE;
        String explanation = "Keine Aktion erforderlich.";

        if (state.score >= BAN_THRESHOLD && state.evidenceCount >= MIN_EVIDENCE_FOR_BAN
                && state.signalTypes.size() >= 2) {
            if (automaticBansEnabled) {
                action = DetectionResult.Action.BAN_RECOMMENDED;
                explanation = "Mehrere Signalarten und viele Belege; Admin-Prüfung empfohlen.";
            } else {
                action = DetectionResult.Action.REVIEW_PLAYER;
                explanation = "Hoher Verdacht. Automatische Banns sind deaktiviert; Admin-Prüfung erforderlich.";
            }
        } else if (state.score >= REVIEW_THRESHOLD && state.evidenceCount >= MIN_EVIDENCE_FOR_REVIEW) {
            action = DetectionResult.Action.REVIEW_PLAYER;
            explanation = "Mehrere Hinweise gesammelt; bitte Belege durch einen Admin prüfen.";
        } else if (state.score >= ALERT_THRESHOLD) {
            action = DetectionResult.Action.ALERT_ADMIN;
            explanation = "Auffälligkeit erkannt; weiter beobachten, noch keine Strafe.";
        }

        state.lastAction = action;
        state.lastExplanation = explanation;
        return result(playerId, state, action, explanation);
    }

    /** Returns immutable assessment snapshots ordered from highest to lowest suspicion. */
    public synchronized List<DetectionResult> getActiveResults() {
        return getActiveResults(Instant.now());
    }

    synchronized List<DetectionResult> getActiveResults(Instant now) {
        if (now == null) throw new IllegalArgumentException("now is required");
        List<DetectionResult> results = new ArrayList<>();
        for (Map.Entry<UUID, PlayerState> entry : players.entrySet()) {
            PlayerState state = entry.getValue();
            decay(state, now);
            if (state.evidenceCount > 0 && state.score > 0.0) {
                results.add(result(entry.getKey(), state, state.lastAction, state.lastExplanation));
            }
        }
        results.sort(Comparator.comparingDouble(DetectionResult::getSuspicionScore).reversed());
        return List.copyOf(results);
    }

    private DetectionResult result(UUID playerId, PlayerState state,
                                   DetectionResult.Action action, String explanation) {
        return new DetectionResult(playerId, state.score, action,
                state.evidenceCount, state.signalTypes, explanation);
    }

    public synchronized void forget(UUID playerId) { players.remove(playerId); }

    private void decay(PlayerState state, Instant now) {
        if (state.lastUpdated == null || now.isBefore(state.lastUpdated)) return;
        Duration sinceEvidence = Duration.between(state.lastUpdated, now);
        Instant decayBase = state.lastDecayAt == null ? state.lastUpdated : state.lastDecayAt;
        long minutes = Duration.between(decayBase, now).toMinutes();
        if (minutes > 0) {
            state.score *= Math.pow(0.80, minutes);
            state.lastDecayAt = decayBase.plus(Duration.ofMinutes(minutes));
        }
        if (sinceEvidence.compareTo(EVIDENCE_WINDOW) >= 0) {
            state.score = 0.0;
            state.evidenceCount = 0;
            state.signalTypes.clear();
            state.lastSignalByType.clear();
            state.lastAction = DetectionResult.Action.NONE;
            state.lastExplanation = "Belege sind abgelaufen.";
        }
    }

    private static final class PlayerState {
        private double score;
        private int evidenceCount;
        private final EnumSet<DetectionSignal.Type> signalTypes =
                EnumSet.noneOf(DetectionSignal.Type.class);
        private final Map<DetectionSignal.Type, Instant> lastSignalByType =
                new EnumMap<>(DetectionSignal.Type.class);
        private Instant lastUpdated;
        private Instant lastDecayAt;
        private String lastDescription = "";
        private DetectionResult.Action lastAction = DetectionResult.Action.NONE;
        private String lastExplanation = "Noch keine Bewertung.";
    }
}
