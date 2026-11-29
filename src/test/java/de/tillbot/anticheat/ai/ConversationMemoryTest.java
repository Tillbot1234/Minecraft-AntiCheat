package de.tillbot.anticheat.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;
import java.util.UUID;

class ConversationMemoryTest {
    @Test
    void keepsRecentMessagesAndBotIdentity() {
        ConversationMemory memory = new ConversationMemory();
        UUID player = UUID.randomUUID();
        memory.addUserMessage(player, "ai-01", "Hallo", 100L);
        memory.addBotReply(player, "Hi!", 200L);
        ConversationMemory.Context context = memory.get(player);
        assertNotNull(context);
        assertEquals("ai-01", context.getBotId());
        assertEquals(200L, context.getLastInteractionAt());
        assertEquals(2, context.getRecentMessages().size());
    }

    @Test
    void limitsStoredHistoryToEightMessages() {
        ConversationMemory memory = new ConversationMemory();
        UUID player = UUID.randomUUID();
        for (int i = 0; i < 10; i++) memory.addUserMessage(player, "ai-02", "Nachricht " + i, i);
        assertEquals(8, memory.get(player).getRecentMessages().size());
        assertEquals("Spieler: Nachricht 2", memory.get(player).getRecentMessages().get(0));
    }
    
    @Test
    void forgetRemovesPlayerContext() {
        ConversationMemory memory = new ConversationMemory();
        UUID player = UUID.randomUUID();
        memory.addUserMessage(player, "ai-01", "Hallo", 100L);
        memory.forget(player);
        assertNull(memory.get(player));
    }
}