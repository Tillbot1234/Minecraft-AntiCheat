package de.tillbot.anticheat.core;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Detects repeated reach outliers from server-measured distances.
 * Latency compensation is not implemented by the current Bukkit adapter.
 */
public final class ReachDetector {
    private static final Duration OUTLIER_WINDOW = Duration.ofSeconds(10);
    private final int requiredOutliers;
    private final Map<UUID, PlayerReachState> states = new HashMap<>();

    public ReachDetector(int requiredOutliers) {
        if (requiredOutliers < 2) {
            throw new IllegalArgumentException("requiredOutliers must be at least 2");
        }
        this.requiredOutliers = requiredOutliers;
    }

    public synchronized Optional<DetectionSignal> observe(UUID attackerId,
                                                            double measuredDistance,
                                                            double allowedDistance,
                                                            boolean serverLagging,
                                                            Instant observedAt) {
        if (attackerId == null || observedAt == null
                || !isFiniteNonNegative(measuredDistance)
                || !isFiniteNonNegative(allowedDistance)) {
            throw new IllegalArgumentException("Valid player, distances and timestamp are required");
        }
        if (serverLagging) {
            states.remove(attackerId);
            return Optional.empty();
        }

        PlayerReachState state = states.computeIfAbsent(attackerId, ignored -> new PlayerReachState());
        if (state.lastOutlierAt != null
                && (observedAt.isBefore(state.lastOutlierAt)
                || Duration.between(state.lastOutlierAt, observedAt).compareTo(OUTLIER_WINDOW) > 0)) {
            state.count = 0;
        }

        if (measuredDistance <= allowedDistance) {
            states.remove(attackerId);
            return Optional.empty();
        }

        state.count++;
        state.lastOutlierAt = observedAt;
        if (state.count >= requiredOutliers) {
            states.remove(attackerId);
            return Optional.of(new DetectionSignal(DetectionSignal.Type.REACH,
                    60.0, 0.60,
                    "Wiederholte Reichweiten-Abweichung innerhalb von zehn Sekunden; Ping-Ausgleich fehlt.",
                    observedAt));
        }
        return Optional.empty();
    }

    public synchronized void forget(UUID playerId) {
        states.remove(playerId);
    }

    private static boolean isFiniteNonNegative(double value) {
        return value >= 0.0 && !Double.isNaN(value) && !Double.isInfinite(value);
    }

    private static final class PlayerReachState {
        private int count;
        private Instant lastOutlierAt;
    }
}
