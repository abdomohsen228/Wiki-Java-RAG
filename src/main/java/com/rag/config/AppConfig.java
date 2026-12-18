package com.rag.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AppConfig {
    private final Map<String, String> env = new HashMap<>();

    public AppConfig() {
        loadDotEnv(Path.of(".env"));
    }

    private void loadDotEnv(Path path) {
        if (!Files.exists(path)) return;
        try {
            List<String> lines = Files.readAllLines(path);
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;

                int eqIndex = trimmed.indexOf('=');
                if (eqIndex > 0) {
                    String key = trimmed.substring(0, eqIndex).trim();
                    String value = trimmed.substring(eqIndex + 1).trim();
                    // Strip surrounding quotes if present
                    if ((value.startsWith("\"") && value.endsWith("\"")) ||
                            (value.startsWith("'") && value.endsWith("'"))) {
                        value = value.substring(1, value.length() - 1);
                    }
                    env.put(key, value);
                }
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not read .env file: " + e.getMessage());
        }
    }

    public String get(String key, String defaultValue) {
        String sysVal = System.getenv(key);
        if (sysVal != null && !sysVal.isBlank()) return sysVal;
        return env.getOrDefault(key, defaultValue);
    }

    public String getRequired(String key) {
        String value = get(key, null);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required config key: " + key);
        }
        return value;
    }

    public int getInt(String key, int defaultValue) {
        String val = get(key, null);
        return (val == null || val.isBlank()) ? defaultValue : Integer.parseInt(val);
    }

    // Typed getters for your RAG pipeline
    public String openAiApiKey() { return getRequired("OPENAI_API_KEY"); }
    public String embeddingModel() { return get("EMBEDDING_MODEL", "text-embedding-3-small"); }
    public String llmModel() { return get("LLM_MODEL", "gpt-4o-mini"); }
    public int chunkSizeWords() { return getInt("CHUNK_SIZE_WORDS", 150); }
    public int chunkOverlapWords() { return getInt("CHUNK_OVERLAP_WORDS", 30); }
    public int topK() { return getInt("TOP_K", 3); }
}