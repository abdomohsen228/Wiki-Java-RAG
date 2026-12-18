package com.rag.scoring;

import com.rag.model.Chunk;
import com.rag.model.ScoredChunk;

import java.util.*;

public class HybridScorer {

    public List<ScoredChunk> scoreAndRank(String query, double[] queryVec, List<Chunk> chunks, int topK) {
        Set<String> queryTerms = tokenize(query);

        List<ScoredChunk> scored = new ArrayList<>();
        for (Chunk c : chunks) {
            double vecScore = cosineSimilarity(queryVec, c.embedding());
            double kwScore = keywordOverlapScore(queryTerms, tokenize(c.text()));
            // Weighted blend: 75% semantic vector + 25% exact keyword match
            double finalScore = (0.75 * vecScore) + (0.25 * kwScore);
            scored.add(new ScoredChunk(c, vecScore, kwScore, finalScore));
        }

        scored.sort(Comparator.comparingDouble(ScoredChunk::finalScore).reversed());
        return scored.subList(0, Math.min(topK, scored.size()));
    }
    //1. Semantic Search (75%) – Finds documents with similar meanings using embeddings and cosine similarity.
    private double cosineSimilarity(double[] a, double[] b) {
        double dot = 0.0, normA = 0.0, normB = 0.0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        if (normA == 0.0 || normB == 0.0) return 0.0;
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

   // 2. Keyword Search (25%) – Finds documents containing the same keywords as the user's query.
    private double keywordOverlapScore(Set<String> queryTerms, Set<String> docTerms) {
        if (queryTerms.isEmpty()) return 0.0;
        long matches = queryTerms.stream().filter(docTerms::contains).count();
        return (double) matches / queryTerms.size();
    }
    // Extracting keywords
    private Set<String> tokenize(String text) {
        Set<String> tokens = new HashSet<>(); // remove duplicates
        for (String w : text.toLowerCase().split("\\W+")) {
            if (w.length() > 2) tokens.add(w);
        }
        return tokens;
    }
}