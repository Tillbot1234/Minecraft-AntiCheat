package de.tillbot.anticheat.core;

import java.time.Duration;
import java.time.Instant;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * First version of the anti-cheat decision core.
 *
 * Server adapters must only submit validated observations. This engine scores
 * evidence and recommends an action; it never kicks or bans a player itself.
 */
public final class DetectionEngine {
    private static final double MAX_POINTS_PER_SIGNAL = 25.0;
    private static final double ALERT_THRESHOLD = 20.0;
    private static final double REVIEW_THRESHOLD = 45.0;
    private static final double BAN_THRESHOLD = 85.0;
    private static final int MIN_EVIDENCE_FOR_REVIEW = 3;
    private static final int MIN_EVIDENCE_FOR_BAN = 5;

    private final Map<UUID, PlayerState> players = new HashMap<>();
    private final boolean automaticBansEnabled;

    /** Automatic bans default to disabled. */
    public DetectionEngine() {
        this(false);
    }

    public DetectionEngine(boolean automaticBansEnabled) {
        this.automaticBansEnabled = automaticBansEnabled;
    }

    public synchronized DetectionResult evaluate(UUID playerId,
                                                   DetectionSignal signal,
                                                   Instant now) {
        if (playerId == null || signal == null || now == null) {
            throw new IllegalArgumentException("playerId, signal and now are required");
        }

        PlayerState state = players.computeIfAbsent(playerId, ignored -> new PlayerState());
        decay(state, now);

        double points = signal.getSeverity() * signal.getConfidence() / 100.0;
        points = Math.min(MAX_POINTS_PER_SIGNAL, points);
        state.score = Math.min(100.0, state.score + points);
        state.evidenceCount++;
        state.signalTypes.add(signal.getType());
        state.lastUpdated = now;
        state.lastDescription = signal.getDescription();

        DetectionResult.Action action = DetectionResult.Action.NONE;
        String explanation = "Keine Aktion erforderlich.";

        if (state.score >= BAN_THRESHOLD
                && state.evidenceCount >= MIN_EVIDENCE_FOR_BAN
                && state.signalTypes.size() >= 2) {
            if (automaticBansEnabled) {
                action = DetectionResult.Action.BAN_RECOMMENDED;
                explanation = "Mehrere unabhängige Signalarten und viele Belege; Bann zur Prüfung empfohlen.";
            } else {
                action = DetectionResult.Action.REVIEW_PLAYER;
                explanation = "Hoher Verdacht. Automatische Banns sind deaktiviert; Admin-Prüfung erforderlich.";
            }
        } else if (state.score >= REVIEW_THRESHOLD
                && state.evidenceCount >= MIN_EVIDENCE_FOR_REVIEW) {
            action = DetectionResult.Action.REVIEW_PLAYER;
            explanation = "Mehrere Hinweise gesammelt; bitte Belege durch einen Admin prüfen.";
        } else if (state.score >= ALERT_THRESHOLD) {
            action = DetectionResult.Action.ALERT_ADMIN;
            explanation = "Auffälligkeit erkannt; weiter beobachten, noch keine Strafe.";
        }

        return new DetectionResult(playerId, state.score, action,
                state.evidenceCount, state.signalTypes, explanation);
    }

    /** Call when a player leaves, or periodically to discard old state. */
    public synchronized void forget(UUID playerId) {
        players.remove(playerId);
    }

    private void decay(PlayerState state, Instant now) {
        if (state.lastUpdated == null) return;
        long minutes = Math.max(0L, Duration.between(state.lastUpdated, now).toMinutes());
        if (minutes > 0) {
            // Suspicion fades over time so old, isolated incidents do not last forever.
            state.score *= Math.pow(0.80, minutes);
            if (minutes >= 60) {
                state.evidenceCount = 0;
                state.signalTypes.clear();
            }
        }
    }

    private static final class PlayerState {
        private double score;
        private int evidenceCount;
        private final EnumSet<DetectionSignal.Type> signalTypes =
                EnumSet.noneOf(DetectionSignal.Type.class);
        private Instant lastUpdated;
        private String lastDescription = "";
    }
}
