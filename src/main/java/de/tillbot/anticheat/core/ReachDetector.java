package de.tillbot.anticheat.core;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.time.Instant;

/**
 * Detects repeated reach outliers using a distance already measured and
 * latency-compensated by the server adapter. It must not trust client values.
 */
public final class ReachDetector {
    private final int requiredOutliers;
    private final Map<UUID, Integer> outlierCounts = new HashMap<>();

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
            outlierCounts.remove(attackerId);
            return Optional.empty();
        }

        int count = measuredDistance > allowedDistance
                ? outlierCounts.getOrDefault(attackerId, 0) + 1 : 0;
        if (count >= requiredOutliers) {
            outlierCounts.put(attackerId, 0);
            return Optional.of(new DetectionSignal(DetectionSignal.Type.REACH,
                    60.0, 0.60,
                    "Wiederholte Reichweiten-Abweichung anhand serverseitig gemessener Distanzen.",
                    observedAt));
        }
        outlierCounts.put(attackerId, count);
        return Optional.empty();
    }

    public synchronized void forget(UUID playerId) {
        outlierCounts.remove(playerId);
    }

    private static boolean isFiniteNonNegative(double value) {
        return value >= 0.0 && !Double.isNaN(value) && !Double.isInfinite(value);
    }
}
