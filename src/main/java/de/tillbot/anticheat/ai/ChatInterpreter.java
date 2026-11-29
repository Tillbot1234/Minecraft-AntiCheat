package de.tillbot.anticheat.ai;

/** Pluggable boundary for a future language-model-backed chat understanding service. */
public interface ChatInterpreter {
    ChatIntent understand(ChatMessage message);
}