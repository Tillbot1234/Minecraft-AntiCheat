package de.tillbot.anticheat.core;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

/** A reviewable assessment; it does not execute punishments. */
public final class DetectionResult {
    public enum Action {
        NONE, ALERT_ADMIN, REVIEW_PLAYER, BAN_RECOMMENDED
    }

    private final UUID playerId;
    private final double suspicionScore;
    private final Action action;
    private final int evidenceCount;
    private final Set<DetectionSignal.Type> signalTypes;
    private final String explanation;

    public DetectionResult(UUID playerId, double suspicionScore, Action action,
                           int evidenceCount, Set<DetectionSignal.Type> signalTypes,
                           String explanation) {
        this.playerId = playerId;
        this.suspicionScore = suspicionScore;
        this.action = action;
        this.evidenceCount = evidenceCount;
        EnumSet<DetectionSignal.Type> copy = signalTypes.isEmpty()
                ? EnumSet.noneOf(DetectionSignal.Type.class)
                : EnumSet.copyOf(signalTypes);
        this.signalTypes = Collections.unmodifiableSet(copy);
        this.explanation = explanation;
    }

    public UUID getPlayerId() { return playerId; }
    public double getSuspicionScore() { return suspicionScore; }
    public Action getAction() { return action; }
    public int getEvidenceCount() { return evidenceCount; }
    public Set<DetectionSignal.Type> getSignalTypes() { return signalTypes; }
    public String getExplanation() { return explanation; }
}
