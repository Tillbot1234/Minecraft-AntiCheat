package de.tillbot.anticheat.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class OpenAiResponsesClientTest {
    @Test
    void extractsAndUnescapesResponseText() {
        String json = "{\"output\":[{\"type\":\"message\",\"content\":[{\"type\":\"output_text\",\"text\":\"Hallo \\\"Welt\\\"!\\nAlles gut?\"}]}]}";
        assertEquals("Hallo \"Welt\"!\nAlles gut?", OpenAiResponsesClient.extractOutputText(json));
    }

    @Test
    void combinesMultipleOutputTextParts() {
        String json = "{\"output\":[{\"content\":[{\"type\":\"output_text\",\"text\":\"Hallo\"},{\"type\":\"output_text\",\"text\":\"Welt\"}]}]}";
        assertEquals("Hallo Welt", OpenAiResponsesClient.extractOutputText(json));
    }

    @Test
    void ignoresNonTextOutputParts() {
        String json = "{\"output\":[{\"content\":[{\"type\":\"refusal\",\"refusal\":\"Nicht möglich\"}]}]}";
        assertEquals("", OpenAiResponsesClient.extractOutputText(json));
    }

    @Test
    void returnsEmptyTextForInvalidJsonOrMissingOutput() {
        assertEquals("", OpenAiResponsesClient.extractOutputText("not-json"));
        assertEquals("", OpenAiResponsesClient.extractOutputText("{\"output\":[]}"));
    }
}