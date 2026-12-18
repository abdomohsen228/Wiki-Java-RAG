package com.rag.model;
public record Chunk(String id, String documentId, String text, double[] embedding) {}