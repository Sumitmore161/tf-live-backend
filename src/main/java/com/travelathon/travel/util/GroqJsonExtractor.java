package com.travelathon.travel.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class GroqJsonExtractor {

    private static final ObjectMapper mapper = new ObjectMapper();

    private GroqJsonExtractor() {}

    public static JsonNode extract(String rawGroqResponse) throws Exception {

        JsonNode root = mapper.readTree(rawGroqResponse);
        JsonNode choices = root.path("choices");
        if (!choices.isArray() || choices.isEmpty()) {
            throw new IllegalStateException("Groq response did not contain a completion choice");
        }

        JsonNode choice = choices.get(0);
        if ("length".equals(choice.path("finish_reason").asText())) {
            throw new IllegalStateException(
                    "Groq response was truncated because it reached the completion token limit"
            );
        }

        String content = choice
                .path("message")
                .path("content")
                .asText()
                .trim();

        int start = content.indexOf("{");
        int end = content.lastIndexOf("}");

        if (start == -1 || end == -1 || end <= start) {
            throw new IllegalStateException(
                    "Groq response does not contain valid JSON:\n" + content
            );
        }

        String jsonOnly = content.substring(start, end + 1);

        return mapper.readTree(jsonOnly);
    }
}
