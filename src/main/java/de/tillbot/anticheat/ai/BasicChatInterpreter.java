package de.tillbot.anticheat.ai;

import java.util.Locale;

/** Offline German/English intent fallback; intentionally not represented as a language model. */
public final class BasicChatInterpreter implements ChatInterpreter {
    @Override
    public ChatIntent understand(ChatMessage message) {
        if (message == null) throw new IllegalArgumentException("message is required");
        String text = message.getMessage().toLowerCase(Locale.ROOT).trim();
        if (containsAny(text, "hallo", "hey", "hi", "moin", "guten morgen", "hello", "servus")) return ChatIntent.GREETING;
        if (containsAny(text, "tschüss", "tschuess", "ciao", "bye", "bis später", "goodbye")) return ChatIntent.GOODBYE;
        if (containsAny(text, "danke", "thanks", "thx", "dankeschön")) return ChatIntent.THANKS;
        if (containsAny(text, "hilfe", "help", "kann mir jemand helfen", "wie mache ich", "wie craft", "wie baue")) return ChatIntent.HELP_REQUEST;
        if (containsAny(text, "cheater", "hacker", "hackt", "cheatet", "verdächtig", "verdaechtig", "report", "meldung")) return ChatIntent.CHEAT_REPORT;
        if (containsAny(text, "server laggt", "laggt", "ping", "verbindung", "server down")) return ChatIntent.SERVER_ISSUE;
        if (containsAny(text, "minecraft", "crafting", "craften", "bauen", "bauen", "diamant", "nether", "enderdrache", "redstone", "dorf", "mob", "monster")) return ChatIntent.GAMEPLAY;
        if (text.endsWith("?") || containsAny(text, "warum", "wieso", "weshalb", "wie", "was", "wann", "wo", "wer", "welche")) return ChatIntent.QUESTION;
        return ChatIntent.OTHER;
    }
    private boolean containsAny(String text, String... terms) {
        for (String term : terms) if (text.contains(term)) return true;
        return false;
    }
}