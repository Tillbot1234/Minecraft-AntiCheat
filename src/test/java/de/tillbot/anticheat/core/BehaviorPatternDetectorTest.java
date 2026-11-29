package de.tillbot.anticheat.core;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class BehaviorPatternDetectorTest {
    @Test
    void reportsSustainedVeryHighSwingRate() {
        BehaviorPatternDetector detector = new BehaviorPatternDetector();
        UUID player = UUID.randomUUID();
        Instant start = Instant.parse("2026-01-01T00:00:00Z");
        for (int i = 0; i < 27; i++) {
            assertTrue(detector.observeSwing(player, start.plusMillis(i * 50L)).isEmpty());
        }
        DetectionSignal signal = detector.observeSwing(player, start.plusMillis(1350)).orElseThrow();
        assertEquals(DetectionSignal.Type.AUTOCLICKER, signal.getType());
    }

    @Test
    void reportsRapidSwitchingAcrossManyCombatTargets() {
        BehaviorPatternDetector detector = new BehaviorPatternDetector();
        UUID player = UUID.randomUUID();
        Instant start = Instant.parse("2026-01-01T00:00:00Z");
        for (int i = 0; i < 6; i++) {
            assertTrue(detector.observeHit(player, new UUID(0, i + 1),
                    start.plusMillis(i * 100L)).isEmpty());
        }
        DetectionSignal signal = detector.observeHit(player, new UUID(0, 7),
                start.plusMillis(600)).orElseThrow();
        assertEquals(DetectionSignal.Type.KILLAURA, signal.getType());
    }

    @Test
    void reportsRepeatedUnderfootPlacements() {
        BehaviorPatternDetector detector = new BehaviorPatternDetector();
        UUID player = UUID.randomUUID();
        Instant start = Instant.parse("2026-01-01T00:00:00Z");
        for (int i = 0; i < 3; i++) {
            assertTrue(detector.observeUnderfootPlacement(player, start.plusMillis(i * 200L)).isEmpty());
        }
        assertEquals(DetectionSignal.Type.SCAFFOLD,
                detector.observeUnderfootPlacement(player, start.plusMillis(600)).orElseThrow().getType());
    }

    @Test
    void oldEventsDoNotCountTowardNewWindow() {
        BehaviorPatternDetector detector = new BehaviorPatternDetector();
        UUID player = UUID.randomUUID();
        Instant start = Instant.parse("2026-01-01T00:00:00Z");
        for (int i = 0; i < 20; i++) detector.observeSwing(player, start.plusMillis(i * 50L));
        assertTrue(detector.observeSwing(player, start.plusSeconds(5)).isEmpty());
    }
}
