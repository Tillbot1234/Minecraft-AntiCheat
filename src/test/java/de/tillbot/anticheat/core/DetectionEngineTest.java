package de.tillbot.anticheat.core;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DetectionEngineTest {
    @Test
    void repeatedReachEvidenceTriggersReviewButNeverAutomaticBanByDefault() {
        DetectionEngine engine = new DetectionEngine();
        UUID player = UUID.randomUUID();
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        DetectionSignal signal = new DetectionSignal(DetectionSignal.Type.REACH,
                60.0, 0.60, "reach outlier", now);
        DetectionResult first = engine.evaluate(player, signal, now);
        assertEquals(DetectionResult.Action.ALERT_ADMIN, first.getAction());
        DetectionResult throttled = engine.evaluate(player, signal, now.plusMillis(100));
        assertEquals(DetectionResult.Action.NONE, throttled.getAction());
        DetectionResult second = engine.evaluate(player, signal, now.plusSeconds(3));
        assertEquals(DetectionResult.Action.ALERT_ADMIN, second.getAction());
        DetectionResult third = engine.evaluate(player, signal, now.plusSeconds(6));
        assertEquals(DetectionResult.Action.REVIEW_PLAYER, third.getAction());
        assertNotEquals(DetectionResult.Action.BAN_RECOMMENDED, third.getAction());
    }

    @Test
    void scoreIsBoundedAtOneHundred() {
        DetectionEngine engine = new DetectionEngine();
        UUID player = UUID.randomUUID();
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        DetectionSignal signal = new DetectionSignal(DetectionSignal.Type.SPEED,
                100.0, 1.0, "test", now);
        DetectionResult result = null;
        for (int i = 0; i < 10; i++) result = engine.evaluate(player, signal, now.plusSeconds(i * 3L));
        assertNotNull(result);
        assertEquals(100.0, result.getSuspicionScore());
    }

    @Test
    void evidenceExpiresAfterFiveMinutes() {
        DetectionEngine engine = new DetectionEngine();
        UUID player = UUID.randomUUID();
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        DetectionSignal reach = new DetectionSignal(DetectionSignal.Type.REACH,
                60.0, 0.60, "reach", now);
        engine.evaluate(player, reach, now);
        DetectionSignal speed = new DetectionSignal(DetectionSignal.Type.SPEED,
                60.0, 0.60, "speed", now.plus(Duration.ofMinutes(6)));
        DetectionResult result = engine.evaluate(player, speed, now.plus(Duration.ofMinutes(6)));
        assertEquals(1, result.getEvidenceCount());
        assertEquals(1, result.getSignalTypes().size());
    }
}
