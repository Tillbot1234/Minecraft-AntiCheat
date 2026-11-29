package de.tillbot.anticheat.ai;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Immutable public-chat input for the AI core. A Paper adapter must create this from chat events. */
public final class ChatMessage {
    private final UUID senderId;
    private final String senderName;
    private final String message;
    private final Instant sentAt;

    public ChatMessage(UUID senderId, String senderName, String message, Instant sentAt) {
        this.senderId = Objects.requireNonNull(senderId, "senderId");
        this.senderName = Objects.requireNonNull(senderName, "senderName");
        this.message = Objects.requireNonNull(message, "message").trim();
        this.sentAt = Objects.requireNonNull(sentAt, "sentAt");
        if (this.message.isEmpty() || this.message.length() > 512) {
            throw new IllegalArgumentException("Chat message must contain 1 to 512 characters");
        }
    }

    public UUID getSenderId() { return senderId; }
    public String getSenderName() { return senderName; }
    public String getMessage() { return message; }
    public Instant getSentAt() { return sentAt; }
}