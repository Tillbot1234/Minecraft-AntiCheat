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
    @Test
    void reportsExtremeBlockPlacementBurst() {
        BehaviorPatternDetector detector = new BehaviorPatternDetector();
        UUID player = UUID.randomUUID();
        Instant start = Instant.parse("2026-01-01T00:00:00Z");
        for (int i = 0; i < 13; i++) {
            assertTrue(detector.observeBlockPlace(player, start.plusMillis(i * 50L)).isEmpty());
        }
        assertEquals(DetectionSignal.Type.FAST_PLACE,
                detector.observeBlockPlace(player, start.plusMillis(650)).orElseThrow().getType());
    }

    @Test
    void reportsExtremeBlockBreakBurst() {
        BehaviorPatternDetector detector = new BehaviorPatternDetector();
        UUID player = UUID.randomUUID();
        Instant start = Instant.parse("2026-01-01T00:00:00Z");
        for (int i = 0; i < 11; i++) {
            assertTrue(detector.observeBlockBreak(player, start.plusMillis(i * 50L)).isEmpty());
        }
        assertEquals(DetectionSignal.Type.FAST_BREAK,
                detector.observeBlockBreak(player, start.plusMillis(550)).orElseThrow().getType());
    }

    @Test
    void blockRateWindowsExpireIndependently() {
        BehaviorPatternDetector detector = new BehaviorPatternDetector();
        UUID player = UUID.randomUUID();
        Instant start = Instant.parse("2026-01-01T00:00:00Z");
        for (int i = 0; i < 10; i++) detector.observeBlockBreak(player, start.plusMillis(i * 40L));
        assertTrue(detector.observeBlockBreak(player, start.plusSeconds(2)).isEmpty());
        assertTrue(detector.observeBlockPlace(player, start).isEmpty());
    }
}
