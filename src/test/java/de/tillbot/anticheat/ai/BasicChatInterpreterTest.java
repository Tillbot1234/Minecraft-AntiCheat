package de.tillbot.anticheat.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.UUID;

class BasicChatInterpreterTest {
    private final BasicChatInterpreter interpreter = new BasicChatInterpreter();

    @Test
    void recognizesGermanGreeting() {
        assertEquals(ChatIntent.GREETING, interpreter.understand(message("Moin RechnerBot!")));
    }

    @Test
    void recognizesMinecraftGameplayTopic() {
        assertEquals(ChatIntent.GAMEPLAY, interpreter.understand(message("Wie baue ich eine Redstone-Farm?")));
    }

    private ChatMessage message(String text) {
        return new ChatMessage(UUID.randomUUID(), "Testspieler", text, Instant.now());
    }
}