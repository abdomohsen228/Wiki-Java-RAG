package com.rag.embedding;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
// The embedding dimension is not the number of words, tokens, documents, or chunks. It's the number of numerical values representing one piece of text.
public class OpenAiEmbeddingClient {
    private final String apiKey;
    private final String model;
    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public OpenAiEmbeddingClient(String apiKey, String model) {
        this.apiKey = apiKey;
        this.model = model; // e.g., "text-embedding-3-small"
    }

    public double[] embed(String text) throws Exception {
        String body = mapper.writeValueAsString(Map.of(
                "model", model,
                "input", text
        ));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.openai.com/v1/embeddings"))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException(
                    "OpenAI Embeddings API error (HTTP " + response.statusCode() + "): " + response.body()
            );
        }

        JsonNode root = mapper.readTree(response.body());
        JsonNode dataNode = root.path("data");
        if (!dataNode.isArray() || dataNode.isEmpty()) {
            throw new RuntimeException("Unexpected response from OpenAI: " + response.body());
        }

        JsonNode vectorNode = dataNode.get(0).path("embedding");

        double[] vector = new double[vectorNode.size()];
        for (int i = 0; i < vectorNode.size(); i++) {
            vector[i] = vectorNode.get(i).asDouble();
        }
        return vector;
    }
}