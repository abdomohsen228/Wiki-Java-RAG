package com.rag;

import com.rag.chunking.FixedSizeOverlapChunker;
import com.rag.config.AppConfig;
import com.rag.embedding.OpenAiEmbeddingClient;
import com.rag.ingestion.WebFetcher;
import com.rag.llm.OpenAiLlmClient;
import com.rag.model.Chunk;
import com.rag.model.Document;
import com.rag.model.ScoredChunk;
import com.rag.scoring.HybridScorer;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        // 0. Load configuration (.env or system environment variables)
        AppConfig config = new AppConfig();

        // 1. Ingest live online data from Wikipedia
        WebFetcher fetcher = new WebFetcher();
        String topic = "Retrieval-augmented generation";
        Document doc = fetcher.fetchWikipediaArticle(topic);
        System.out.printf("Fetched: %s (%d chars)%n", doc.title(), doc.content().length());

        // 2. Chunk document with fixed size and overlap
        FixedSizeOverlapChunker chunker = new FixedSizeOverlapChunker(
                config.chunkSizeWords(),
                config.chunkOverlapWords()
        );
        List<Chunk> rawChunks = chunker.chunk(doc);
        System.out.printf("Created %d chunks (size=%d, overlap=%d).%n",
                rawChunks.size(), config.chunkSizeWords(), config.chunkOverlapWords());

        // 3. Embed chunks
        OpenAiEmbeddingClient embedder = new OpenAiEmbeddingClient(
                config.openAiApiKey(),
                config.embeddingModel()
        );
        List<Chunk> embeddedChunks = new ArrayList<>();
        System.out.print("Embedding chunks");
        for (Chunk c : rawChunks) {
            double[] vec = embedder.embed(c.text());
            embeddedChunks.add(new Chunk(c.id(), c.documentId(), c.text(), vec));
            System.out.print(".");
        }
        System.out.println(" done.");

        // 4. Embed query, score (hybrid: vector + keyword), and rank
        String question = "What are the main limitations of RAG?";
        System.out.println("\nQuestion: " + question);

        double[] queryVec = embedder.embed(question);
        HybridScorer scorer = new HybridScorer();
        List<ScoredChunk> topChunks = scorer.scoreAndRank(
                question,
                queryVec,
                embeddedChunks,
                config.topK()
        );

        System.out.println("\n--- Top Retrieved Chunks ---");
        for (int i = 0; i < topChunks.size(); i++) {
            ScoredChunk sc = topChunks.get(i);
            String preview = sc.chunk().text().replace("\n", " ");
            preview = preview.substring(0, Math.min(100, preview.length()));
            System.out.printf("%d. Final: %.3f (Vec: %.3f, KW: %.3f) | %s...%n",
                    i + 1, sc.finalScore(), sc.vectorScore(), sc.keywordScore(), preview);
        }

        // 5. Generate grounded answer with LLM
        OpenAiLlmClient llm = new OpenAiLlmClient(
                config.openAiApiKey(),
                config.llmModel()
        );
        String answer = llm.generateAnswer(question, topChunks);

        System.out.println("\n--- Answer ---");
        System.out.println(answer);
        System.out.println("\nSource: " + doc.sourceUrl());
    }
}