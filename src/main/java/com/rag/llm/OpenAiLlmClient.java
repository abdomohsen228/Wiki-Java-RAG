package com.rag.llm;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rag.model.ScoredChunk;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class OpenAiLlmClient {
    private final String apiKey;
    private final String model;
    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public OpenAiLlmClient(String apiKey, String model) {
        this.apiKey = apiKey;
        this.model = model; // e.g., "gpt-4o-mini"
    }

    public String generateAnswer(String question, List<ScoredChunk> topChunks) throws Exception {
        String context = topChunks.stream()
                .map(sc -> "[Score: " + String.format("%.3f", sc.finalScore()) + "] " + sc.chunk().text())
                .collect(Collectors.joining("\n\n---\n\n"));

        String systemPrompt = """
                You are a factual assistant. Answer the user's question using ONLY the provided context.
                If the answer is not in the context, say "I don't have enough information in the provided context."
                """;

        String userPrompt = "Context:\n" + context + "\n\nQuestion: " + question;

        String body = mapper.writeValueAsString(Map.of(
                "model", model,
                "temperature", 0.2,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                )
        ));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.openai.com/v1/chat/completions"))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        return mapper.readTree(response.body())
                .path("choices").get(0).path("message").path("content").asText();
    }
}