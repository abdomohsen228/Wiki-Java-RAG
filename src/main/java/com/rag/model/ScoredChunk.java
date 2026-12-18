package com.rag.model;
public record ScoredChunk(Chunk chunk, double vectorScore, double keywordScore, double finalScore) {}