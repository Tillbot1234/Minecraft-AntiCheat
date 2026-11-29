package de.tillbot.anticheat.ai;

import java.util.Locale;

/**
 * Small offline fallback for common German/English chat intents.
 * This is deliberately not described as an LLM and must be replaced or extended
 * by a language-model provider for contextual, open-ended understanding.
 */
public final class BasicChatInterpreter implements ChatInterpreter {
    @Override
    public ChatIntent understand(ChatMessage message) {
        if (message == null) throw new IllegalArgumentException("message is required");
        String text = message.getMessage().toLowerCase(Locale.ROOT).trim();
        if (containsAny(text, "hallo", "hey", "hi", "moin", "guten morgen", "hello")) {
            return ChatIntent.GREETING;
        }
        if (containsAny(text, "tschüss", "tschuess", "ciao", "bye", "bis später", "goodbye")) {
            return ChatIntent.GOODBYE;
        }
        if (containsAny(text, "hilfe", "help", "kann mir jemand helfen", "wie mache ich")) {
            return ChatIntent.HELP_REQUEST;
        }
        if (containsAny(text, "cheater", "hacker", "hackt", "cheatet", "verdächtig", "verdaechtig", "report")) {
            return ChatIntent.CHEAT_REPORT;
        }
        if (text.endsWith("?") || containsAny(text, "warum", "wieso", "weshalb", "wie", "was", "wann", "wo", "wer")) {
            return ChatIntent.QUESTION;
        }
        return ChatIntent.OTHER;
    }

    private boolean containsAny(String text, String... terms) {
        for (String term : terms) if (text.contains(term)) return true;
        return false;
    }
}