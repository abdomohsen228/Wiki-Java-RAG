package com.rag.chunking;

import com.rag.model.Chunk;
import com.rag.model.Document;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class FixedSizeOverlapChunker {
    private final int chunkSizeWords;
    private final int overlapWords;

    public FixedSizeOverlapChunker(int chunkSizeWords, int overlapWords) throws Exception{
        if (overlapWords >= chunkSizeWords) {
            throw new IllegalArgumentException("Overlap must be smaller than chunk size");
        }
        this.chunkSizeWords = chunkSizeWords;
        this.overlapWords = overlapWords;
    }
    public List<Chunk> chunk(Document doc) {
        String[] words = doc.content().split("\\s+");
        List<Chunk> chunks = new ArrayList<>();
        int step = chunkSizeWords - overlapWords;

        for (int i = 0; i < words.length; i += step) {
            int end = Math.min(i + chunkSizeWords, words.length);
            String text = String.join(" ", Arrays.copyOfRange(words, i, end));
            if (!text.isBlank()) {
                chunks.add(new Chunk(UUID.randomUUID().toString(), doc.id(), text, null));
            }
            if (end == words.length) break;
        }
        return chunks;
    }
}
