package de.tillbot.anticheat.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class OpenAiResponsesClientTest {
    @Test
    void extractsAndUnescapesResponseText() {
        String json = "{\"output\":[{\"content\":[{\"type\":\"output_text\",\"text\":\"Hallo \\\"Welt\\\"!\\nAlles gut?\"}]}]}";
        assertEquals("Hallo \"Welt\"!\nAlles gut?", OpenAiResponsesClient.extractOutputText(json));
    }

    @Test
    void returnsEmptyTextWhenResponseHasNoTextField() {
        assertEquals("", OpenAiResponsesClient.extractOutputText("{\"output\":[]}"));
    }
}