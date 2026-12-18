# Wiki-Java-RAG

A minimal Retrieval-Augmented Generation (RAG) pipeline written in pure Java 21 using the standard `java.net.http.HttpClient` and Jackson for JSON handling — without external AI frameworks or vector databases.

## How It Works

The pipeline in [`Main.java`](src/main/java/com/rag/Main.java) runs six stages end-to-end:

1. **Configuration (`AppConfig`)** — Reads settings from system environment variables (taking precedence) or a local `.env` file.
2. **Ingestion (`WebFetcher`)** — Fetches plain-text article content from the Wikipedia MediaWiki API (by default, the `"Retrieval-augmented generation"` article).
3. **Chunking (`FixedSizeOverlapChunker`)** — Splits the fetched article into word-based chunks with configurable size and overlap.
4. **Embedding (`OpenAiEmbeddingClient`)** — Generates vector embeddings for every chunk and the query via OpenAI's `/v1/embeddings` endpoint.
5. **Hybrid Scoring (`HybridScorer`)** — Ranks chunks using a weighted combination of **75% semantic cosine similarity** and **25% keyword overlap**, returning the top `K` chunks.
6. **Answer Generation (`OpenAiLlmClient`)** — Sends the top retrieved chunks as context to OpenAI's `/v1/chat/completions` endpoint (`temperature = 0.2`) to generate a grounded answer (default query: `"What are the main limitations of RAG?"`).

## Project Structure

```text
.
├── .env.example
├── .gitignore
├── pom.xml
└── src/main/java/com/rag/
    ├── Main.java
    ├── chunking/
    │   └── FixedSizeOverlapChunker.java
    ├── config/
    │   └── AppConfig.java
    ├── embedding/
    │   └── OpenAiEmbeddingClient.java
    ├── ingestion/
    │   └── WebFetcher.java
    ├── llm/
    │   └── OpenAiLlmClient.java
    ├── model/
    │   ├── Chunk.java
    │   ├── Document.java
    │   └── ScoredChunk.java
    └── scoring/
        └── HybridScorer.java
```

## Prerequisites

- **Java 21** or higher
- **Maven**
- An **OpenAI API key**

## Configuration

Copy `.env.example` to `.env` and fill in your API key:

```bash
cp .env.example .env
```

> **Note:** `.env` is listed in `.gitignore` so your secrets are never committed to Git.

### Environment Variables

| Variable | Required | Default | Description |
| --- | --- | --- | --- |
| `OPENAI_API_KEY` | Yes | — | Your OpenAI API key |
| `EMBEDDING_MODEL` | No | `text-embedding-3-small` | OpenAI embedding model name |
| `LLM_MODEL` | No | `gpt-4o-mini` | OpenAI chat completion model name |
| `CHUNK_SIZE_WORDS` | No | `150` | Number of words per chunk |
| `CHUNK_OVERLAP_WORDS` | No | `30` | Overlapping words between consecutive chunks (must be `< CHUNK_SIZE_WORDS`) |
| `TOP_K` | No | `3` | Number of top-ranked chunks passed to the LLM |

System environment variables override values defined in `.env`.

## Build & Run

Compile the project with Maven:

```bash
mvn compile
```

Run `com.rag.Main` using Maven:

```bash
mvn exec:java -Dexec.mainClass="com.rag.Main"
```

Or run `com.rag.Main` directly from your IDE (e.g., IntelliJ IDEA) from the project root directory so `.env` is discovered automatically.
