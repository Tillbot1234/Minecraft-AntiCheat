package de.tillbot.anticheat.ai;

import java.util.List;

/** Context-aware offline responses. Open-ended knowledge still requires an external LLM provider. */
public final class BasicChatResponder {
    public String createReply(AiBotProfile bot, ChatIntent intent, String message, List<String> history) {
        String previousTopic = history.size() >= 2 ? history.get(history.size() - 2) : "";
        switch (intent) {
            case GREETING: return "Hallo! Ich bin " + bot.getDisplayName() + ". Was hast du heute vor?";
            case HELP_REQUEST: return "Klar, ich helfe dir. Geht es ums Craften, Bauen, Kämpfen oder um etwas am Server?";
            case CHEAT_REPORT: return "Danke für den Hinweis. Nenne bitte den Spielernamen und beschreibe kurz, was du beobachtet hast. Eine Chatmeldung allein ist kein Beweis; das Team muss Serverdaten prüfen.";
            case GOODBYE: return "Bis später! Viel Spaß auf dem Server.";
            case THANKS: return "Gern! Wenn noch etwas ist, schreib mir einfach wieder.";
            case SERVER_ISSUE: return "Wenn der Server laggt, kann das an hoher Serverlast oder deiner Verbindung liegen. Betrifft es alle oder nur dich?";
            case GAMEPLAY: return gameplayReply(bot, message);
            case QUESTION:
                if (!previousTopic.isEmpty()) return "Du fragst gerade im Zusammenhang mit '" + shorten(previousTopic) + "'. Kannst du den Punkt noch etwas genauer beschreiben?";
                return "Ich habe deine Frage gesehen. Ich kann einfache Minecraft-Themen erkennen, aber noch nicht frei auf jedes Wissen zugreifen. Was genau möchtest du wissen?";
            default:
                if (message.toLowerCase().contains("du")) return "Ich bin da. Erzähl mir etwas genauer, was du meinst, dann kann ich gezielter antworten.";
                return "Okay, ich höre zu. Meinst du das im Zusammenhang mit Minecraft oder etwas anderem?";
        }
    }
    private String gameplayReply(AiBotProfile bot, String message) {
        String text = message.toLowerCase();
        if (text.contains("diamant")) return "Für Diamanten lohnt sich das Erkunden tiefer Höhlen. Nimm genug Fackeln und sichere deinen Rückweg.";
        if (text.contains("redstone")) return "Redstone kann Schaltungen und automatische Farmen steuern. Was möchtest du damit bauen?";
        if (text.contains("nether")) return "Im Nether ist Vorbereitung wichtig: Nimm passende Ausrüstung mit und markiere deinen Rückweg.";
        if (text.contains("craft") || text.contains("craften")) return "Sag mir den Gegenstand, den du herstellen möchtest, dann kann ich dir beim Rezept helfen.";
        if (text.contains("bauen")) return "Cooles Bauprojekt! Suchst du Ideen für ein Haus, eine Farm oder eine Redstone-Konstruktion?";
        return bot.getPersonality() + ": Klingt nach einem Minecraft-Thema. Was ist dein konkretes Ziel?";
    }
    private String shorten(String value) { return value.length() > 80 ? value.substring(0, 77) + "..." : value; }
}