package com.travelathon.travel.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;

class GroqJsonExtractorTest {

    @Test
    void extractsJsonFromCompletedGroqResponse() throws Exception {
        String response = """
                {
                  "choices": [{
                    "finish_reason": "stop",
                    "message": {"content": "{\\"days\\": []}"}
                  }]
                }
                """;

        JsonNode result = GroqJsonExtractor.extract(response);

        assertTrue(result.path("days").isArray());
        assertEquals(0, result.path("days").size());
    }

    @Test
    void reportsWhenGroqTruncatesCompletionAtTokenLimit() {
        String response = """
                {
                  "choices": [{
                    "finish_reason": "length",
                    "message": {"content": "{\\"days\\": ["}
                  }]
                }
                """;

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> GroqJsonExtractor.extract(response)
        );

        assertTrue(exception.getMessage().contains("completion token limit"));
    }
}
