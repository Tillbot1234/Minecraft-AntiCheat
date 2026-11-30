package de.tillbot.anticheat.core;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class MovementDetectorTest {
    @Test
    void requiresRepeatedSpeedSamplesBeforeSignalling() {
        MovementDetector detector = new MovementDetector(0.3, 0.6, 3);
        UUID player = UUID.randomUUID();
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        MovementSample sample = sample(now, 0.5, 0.0, false, false, false);
        assertTrue(detector.observe(player, sample).isEmpty());
        assertTrue(detector.observe(player, sample(now.plusMillis(50), 0.5, 0.0, false, false, false)).isEmpty());
        assertEquals(DetectionSignal.Type.SPEED,
                detector.observe(player, sample(now.plusMillis(100), 0.5, 0.0, false, false, false))
                        .orElseThrow().getType());
    }

    @Test
    void requiresRepeatedVerticalRiseSamplesBeforeFlySignal() {
        MovementDetector detector = new MovementDetector(0.8, 0.6, 2);
        UUID player = UUID.randomUUID();
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        assertTrue(detector.observe(player, sample(now, 0.1, 0.4, false, false, false)).isEmpty());
        assertTrue(detector.observe(player,
                sample(now.plusMillis(50), 0.1, 0.7, false, false, false)).isEmpty());
        assertEquals(DetectionSignal.Type.FLY,
                detector.observe(player, sample(now.plusMillis(100), 0.1, 0.7, false, false, false))
                        .orElseThrow().getType());
    }

    @Test
    void ignoresAndResetsSamplesDuringLagOrExemptMovement() {
        MovementDetector detector = new MovementDetector(0.3, 0.6, 2);
        UUID player = UUID.randomUUID();
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        detector.observe(player, sample(now, 0.5, 0.0, false, false, false));
        assertTrue(detector.observe(player,
                sample(now.plusMillis(50), 0.5, 0.0, true, false, false)).isEmpty());
        assertTrue(detector.observe(player,
                sample(now.plusMillis(100), 0.5, 0.0, false, false, false)).isEmpty());
        assertTrue(detector.observe(player,
                sample(now.plusMillis(150), 0.5, 0.0, false, true, false)).isEmpty());
        assertTrue(detector.observe(player,
                sample(now.plusMillis(200), 0.5, 0.0, false, false, false)).isEmpty());
    }

    @Test
    void rejectsInvalidSamplesAndPlayerIds() {
        MovementDetector detector = new MovementDetector(0.3, 0.6, 2);
        assertThrows(IllegalArgumentException.class, () -> detector.observe(null,
                sample(Instant.now(), 0.5, 0.0, false, false, false)));
        assertThrows(IllegalArgumentException.class,
                () -> new MovementSample(Instant.now(), Double.NaN, 0, true,
                        false, false, false, false, false, false, false, false, false));
    }

    private MovementSample sample(Instant at, double speed, double vertical,
                                  boolean lag, boolean vehicle, boolean flight) {
        return new MovementSample(at, speed, vertical, false, vehicle, false,
                false, false, false, false, lag, false, flight);
    }
}
