package com.researchagent.service;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VectorIngestionService {

    private final EmbeddingStore<TextSegment> embeddingStore;
    private final EmbeddingModel embeddingModel;

    // Split into chunks of 1000 characters with a 150-character overlap for context retention
    private final DocumentSplitter documentSplitter = DocumentSplitters.recursive(1000, 150);

    public void ingestScrapedData(String url, String content) {
        log.info("Ingesting data into vector store from URL: {}", url);
        
        try {
            Metadata metadata = Metadata.from("source_url", url);
            Document document = Document.from(content, metadata);

            EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                    .documentSplitter(documentSplitter)
                    .embeddingModel(embeddingModel)
                    .embeddingStore(embeddingStore)
                    .build();

            ingestor.ingest(document);
            log.info("Successfully ingested chunks from URL: {}", url);
        } catch (Exception e) {
            log.error("Failed to ingest data from URL: {}. Error: {}", url, e.getMessage());
        }
    }
}