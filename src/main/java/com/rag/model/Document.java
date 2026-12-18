// Using Java records keeps your domain models immutable and clean.
package com.rag.model;
public record Document(String id, String title, String sourceUrl, String content) {}