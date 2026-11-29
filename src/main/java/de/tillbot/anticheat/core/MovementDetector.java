package de.tillbot.anticheat.core;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Conservative first-pass movement heuristics. It emits review signals only;
 * it does not punish players. Thresholds must be calibrated for the server.
 */
public final class MovementDetector {
    private final double maxHorizontalSpeed;
    private final double maxVerticalRisePerSample;
    private final int requiredConsecutiveSamples;
    private final Map<UUID, PlayerMovementState> states = new HashMap<>();

    public MovementDetector(double maxHorizontalSpeed, double maxVerticalRisePerSample,
                            int requiredConsecutiveSamples) {
        if (!isFinitePositive(maxHorizontalSpeed) || !isFinitePositive(maxVerticalRisePerSample)
                || requiredConsecutiveSamples < 2) {
            throw new IllegalArgumentException("Thresholds must be positive and consecutive samples >= 2");
        }
        this.maxHorizontalSpeed = maxHorizontalSpeed;
        this.maxVerticalRisePerSample = maxVerticalRisePerSample;
        this.requiredConsecutiveSamples = requiredConsecutiveSamples;
    }

    public synchronized Optional<DetectionSignal> observe(UUID playerId, MovementSample sample) {
        if (playerId == null || sample == null) {
            throw new IllegalArgumentException("playerId and sample are required");
        }
        PlayerMovementState state = states.computeIfAbsent(playerId, ignored -> new PlayerMovementState());

        if (sample.isExemptMovement()) {
            state.reset();
            state.lastObservedAt = sample.getObservedAt();
            return Optional.empty();
        }

        if (state.lastObservedAt != null
                && Duration.between(state.lastObservedAt, sample.getObservedAt()).toMillis() > 1500L) {
            state.reset();
        }
        state.lastObservedAt = sample.getObservedAt();

        boolean speedAnomaly = sample.getHorizontalSpeed()
                > maxHorizontalSpeed * (sample.hasSpeedEffect() ? 1.8 : 1.0);
        boolean flyAnomaly = !sample.isOnGround()
                && sample.getVerticalDelta() > maxVerticalRisePerSample;

        state.speedCount = speedAnomaly ? state.speedCount + 1 : 0;
        state.flyCount = flyAnomaly ? state.flyCount + 1 : 0;

        if (state.speedCount >= requiredConsecutiveSamples) {
            state.speedCount = 0;
            return Optional.of(new DetectionSignal(DetectionSignal.Type.SPEED,
                    55.0, 0.55, "Wiederholt ungewöhnlich hohe horizontale Bewegung; Serverwerte prüfen.",
                    sample.getObservedAt()));
        }
        if (state.flyCount >= requiredConsecutiveSamples) {
            state.flyCount = 0;
            return Optional.of(new DetectionSignal(DetectionSignal.Type.FLY,
                    55.0, 0.50, "Wiederholt ungewöhnlicher Aufwärtsimpuls in der Luft; Spielzustand prüfen.",
                    sample.getObservedAt()));
        }
        return Optional.empty();
    }

    public synchronized void forget(UUID playerId) {
        states.remove(playerId);
    }

    private static boolean isFinitePositive(double value) {
        return value > 0.0 && !Double.isNaN(value) && !Double.isInfinite(value);
    }

    private static final class PlayerMovementState {
        private int speedCount;
        private int flyCount;
        private java.time.Instant lastObservedAt;

        private void reset() {
            speedCount = 0;
            flyCount = 0;
        }
    }
}
