package de.tillbot.anticheat.ai;

import java.util.Objects;

/** Configuration identity for one of the five planned in-game AI agents. */
public final class AiBotProfile {
    private final String id;
    private final String displayName;
    private final String personality;

    public AiBotProfile(String id, String displayName, String personality) {
        this.id = Objects.requireNonNull(id, "id");
        this.displayName = Objects.requireNonNull(displayName, "displayName");
        this.personality = Objects.requireNonNull(personality, "personality");
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public String getPersonality() { return personality; }
}