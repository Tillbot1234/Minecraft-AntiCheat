package de.tillbot.anticheat.core;

import java.time.Instant;
import java.util.Objects;

/**
 * Server-measured movement data. A Paper adapter must populate these values
 * from trusted server events, never from client-provided claims.
 */
public final class MovementSample {
    private final Instant observedAt;
    private final double horizontalSpeed;
    private final double verticalDelta;
    private final boolean onGround;
    private final boolean inVehicle;
    private final boolean gliding;
    private final boolean swimming;
    private final boolean levitating;
    private final boolean velocityAffected;
    private final boolean teleported;
    private final boolean serverLagging;
    private final boolean speedEffect;
    private final boolean flightAllowed;

    public MovementSample(Instant observedAt, double horizontalSpeed, double verticalDelta,
                          boolean onGround, boolean inVehicle, boolean gliding,
                          boolean swimming, boolean levitating, boolean velocityAffected,
                          boolean teleported, boolean serverLagging, boolean speedEffect,
                          boolean flightAllowed) {
        this.observedAt = Objects.requireNonNull(observedAt, "observedAt");
        if (!isFinite(horizontalSpeed) || horizontalSpeed < 0.0 || !isFinite(verticalDelta)) {
            throw new IllegalArgumentException("Movement values must be finite; speed cannot be negative");
        }
        this.horizontalSpeed = horizontalSpeed;
        this.verticalDelta = verticalDelta;
        this.onGround = onGround;
        this.inVehicle = inVehicle;
        this.gliding = gliding;
        this.swimming = swimming;
        this.levitating = levitating;
        this.velocityAffected = velocityAffected;
        this.teleported = teleported;
        this.serverLagging = serverLagging;
        this.speedEffect = speedEffect;
        this.flightAllowed = flightAllowed;
    }

    public Instant getObservedAt() { return observedAt; }
    public double getHorizontalSpeed() { return horizontalSpeed; }
    public double getVerticalDelta() { return verticalDelta; }
    public boolean isOnGround() { return onGround; }
    public boolean isInVehicle() { return inVehicle; }
    public boolean isGliding() { return gliding; }
    public boolean isSwimming() { return swimming; }
    public boolean isLevitating() { return levitating; }
    public boolean isVelocityAffected() { return velocityAffected; }
    public boolean isTeleported() { return teleported; }
    public boolean isServerLagging() { return serverLagging; }
    public boolean hasSpeedEffect() { return speedEffect; }
    public boolean isFlightAllowed() { return flightAllowed; }

    public boolean isExemptMovement() {
        return inVehicle || gliding || swimming || levitating || velocityAffected
                || teleported || serverLagging || flightAllowed;
    }

    private static boolean isFinite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }
}
