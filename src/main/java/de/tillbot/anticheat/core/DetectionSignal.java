package de.tillbot.anticheat.core;

import java.time.Instant;
import java.util.Objects;

/**
 * A normalized observation produced by a future Paper event adapter.
 * This class deliberately contains no Bukkit/Paper dependency.
 */
public final class DetectionSignal {
    public enum Type {
        FLY, SPEED, KILLAURA, REACH, TIMER, OTHER
    }

    private final Type type;
    private final double severity;
    private final double confidence;
    private final String description;
    private final Instant observedAt;

    public DetectionSignal(Type type, double severity, double confidence,
                           String description, Instant observedAt) {
        this.type = Objects.requireNonNull(type, "type");
        this.severity = clamp(severity, 0.0, 100.0);
        this.confidence = clamp(confidence, 0.0, 1.0);
        this.description = description == null ? "" : description;
        this.observedAt = Objects.requireNonNull(observedAt, "observedAt");
    }

    public Type getType() { return type; }
    public double getSeverity() { return severity; }
    public double getConfidence() { return confidence; }
    public String getDescription() { return description; }
    public Instant getObservedAt() { return observedAt; }

    private static double clamp(double value, double min, double max) {
        if (Double.isNaN(value) || Double.isInfinite(value)) return min;
        return Math.max(min, Math.min(max, value));
    }
}
