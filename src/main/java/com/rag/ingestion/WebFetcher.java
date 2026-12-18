package com.rag.ingestion;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rag.model.Document;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class WebFetcher {
    private final HttpClient http = HttpClient.newHttpClient();
    //used to convert between Java objects and JSON.
    // It handles both serialization (Java object to JSON) and
    // deserialization (JSON to Java object).
    private final ObjectMapper mapper = new ObjectMapper();
    public Document fetchWikipediaArticle(String topic) throws Exception {
        String encodedTopic = URLEncoder.encode(topic.replace(" ", "_"), StandardCharsets.UTF_8);
        String url = "https://en.wikipedia.org/w/api.php?action=query&prop=extracts&explaintext=1&titles="
                + encodedTopic + "&format=json";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("User-Agent", "PureJavaRag/1.0 (https://github.com/abdomohsen228/Wiki-Java-RAG/)")
                .GET()
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        JsonNode pages = mapper.readTree(response.body()).path("query").path("pages");
        JsonNode firstPage = pages.elements().next();

        String title = firstPage.path("title").asText(topic);
        String extract = firstPage.path("extract").asText("");
        String sourceUrl = "https://en.wikipedia.org/wiki/" + encodedTopic;

        return new Document(UUID.randomUUID().toString(), title, sourceUrl, extract);
    }
}
