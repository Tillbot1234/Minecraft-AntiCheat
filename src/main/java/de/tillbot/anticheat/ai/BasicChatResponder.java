package de.tillbot.anticheat.ai;

/**
 * Deterministic starter responses. This makes the chat path functional without
 * pretending to provide open-ended LLM reasoning; a real model provider can
 * later implement the same boundary.
 */
public final class BasicChatResponder {
    public String createReply(AiBotProfile bot, ChatIntent intent, String originalMessage) {
        switch (intent) {
            case GREETING:
                return "Hallo! Ich bin " + bot.getDisplayName() + ". Was gibt's?";
            case HELP_REQUEST:
                return "Ich helfe gern. Beschreib kurz, wobei du festhängst.";
            case CHEAT_REPORT:
                return "Danke für den Hinweis. Eine Chat-Meldung allein beweist keinen Cheat; das Team sollte die serverseitigen Belege prüfen.";
            case GOODBYE:
                return "Bis später und viel Spaß auf dem Server!";
            case QUESTION:
                return "Gute Frage. Ich habe noch kein vollständiges Sprachmodell angebunden. Kannst du genauer sagen, was du wissen möchtest?";
            default:
                return "Ich habe deine Nachricht gelesen. Ich kann aktuell einfache Chat-Absichten erkennen, lerne aber noch keine freien Gespräche.";
        }
    }
}