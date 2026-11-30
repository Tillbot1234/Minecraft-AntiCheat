package de.tillbot.anticheat.core;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ReachDetectorTest {
    @Test
    void emitsSignalOnlyAfterRepeatedOutliers() {
        ReachDetector detector = new ReachDetector(3);
        UUID player = UUID.randomUUID();
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        assertTrue(detector.observe(player, 4.0, 3.2, false, now).isEmpty());
        assertTrue(detector.observe(player, 4.1, 3.2, false, now.plusMillis(50)).isEmpty());
        assertTrue(detector.observe(player, 4.2, 3.2, false, now.plusMillis(100)).isPresent());
    }

    @Test
    void lagAndNormalHitsResetOutlierSequence() {
        ReachDetector detector = new ReachDetector(2);
        UUID player = UUID.randomUUID();
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        detector.observe(player, 4.0, 3.2, false, now);
        assertTrue(detector.observe(player, 4.0, 3.2, true, now.plusMillis(50)).isEmpty());
        assertTrue(detector.observe(player, 4.0, 3.2, false, now.plusMillis(100)).isEmpty());
        assertTrue(detector.observe(player, 2.8, 3.2, false, now.plusMillis(150)).isEmpty());
        assertTrue(detector.observe(player, 4.0, 3.2, false, now.plusMillis(200)).isEmpty());
    }

    @Test
    void outliersMustOccurWithinTenSeconds() {
        ReachDetector detector = new ReachDetector(2);
        UUID player = UUID.randomUUID();
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        assertTrue(detector.observe(player, 4.0, 3.2, false, now).isEmpty());
        assertTrue(detector.observe(player, 4.0, 3.2, false, now.plusSeconds(11)).isEmpty());
    }

    @Test
    void rejectsInvalidMeasurements() {
        ReachDetector detector = new ReachDetector(2);
        assertThrows(IllegalArgumentException.class, () ->
                detector.observe(UUID.randomUUID(), Double.NaN, 3.2, false, Instant.now()));
    }
}
