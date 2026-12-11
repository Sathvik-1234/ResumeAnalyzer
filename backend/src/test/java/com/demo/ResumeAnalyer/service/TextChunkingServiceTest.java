package com.demo.ResumeAnalyer.service;

import com.demo.ResumeAnalyer.dto.DocumentSection;
import com.demo.ResumeAnalyer.dto.TextChunk;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextChunkingServiceTest {

    private final TextChunkingService chunkingService = new TextChunkingService();

    @Test
    void doesNotSplitIndividualProjectsEvenWithoutBlankLines() {
        String projectOne = "Aspect-Based Sentiment Analysis System\n"
                + "• Built NLP pipeline that enabled aspect-level sentiment extraction across product reviews and summarized user opinions accurately. "
                + "Integrated domain lexicons, transformer embeddings, and evaluation dashboards for continuous quality tracking across hundreds of test records. "
                + "Reduced manual review turnaround by automating topic clustering, confidence scoring, and batch inference pipelines in Python.\n"
                + "• Deployed REST endpoints with FastAPI and benchmarked model latency under concurrent requests for production readiness.";

        String projectTwo = "Intelligent Recommendation System for Crops\n"
                + "• Designed an agricultural machine learning pipeline generating soil and weather recommendations for farmers across seasonal cycles. "
                + "Combined rainfall, humidity, nitrogen, phosphorus, and potassium sensor features into an ensemble classifier with cross-validation.\n"
                + "• Exposed predictions through a Spring Boot API and visualized top crop choices with clear confidence explanations.";

        List<TextChunk> chunks = chunkingService.createChunks(List.of(
                new DocumentSection(1, "Projects", projectOne + "\n" + projectTwo)
        ));

        assertEquals(2, chunks.size());
        assertEquals(projectOne, chunks.get(0).getContent());
        assertEquals(projectTwo, chunks.get(1).getContent());
        assertFalse(chunks.get(0).getContent().contains("Intelligent Recommendation System for Crops"));
        assertTrue(chunks.get(1).getContent().startsWith("Intelligent Recommendation System for Crops"));
        assertEquals(1, chunks.get(0).getChunkId());
        assertEquals(2, chunks.get(1).getChunkId());
    }

    @Test
    void keepsSingleLargeProjectUnderMaxAtomicLimitTogether() {
        String largeProject = "Enterprise Resume Intelligence Platform\n"
                + "• " + "Designed scalable extraction and vector indexing modules. ".repeat(22);

        List<TextChunk> chunks = chunkingService.createChunks(List.of(
                new DocumentSection(1, "Projects", largeProject)
        ));

        assertEquals(1, chunks.size());
        assertEquals(largeProject.trim(), chunks.get(0).getContent());
    }

    @Test
    void splitsOversizedParagraphWithWordAlignedOverlap() {
        StringBuilder longParagraph = new StringBuilder();
        for (int i = 1; i <= 140; i++) {
            longParagraph.append("experience").append(i).append(" ");
        }

        List<TextChunk> chunks = chunkingService.createChunks(List.of(
                new DocumentSection(1, "Summary", longParagraph.toString().trim())
        ));

        assertTrue(chunks.size() >= 2);
        for (TextChunk chunk : chunks) {
            assertTrue(chunk.getContent().length() <= TextChunkingService.CHUNK_SIZE);
        }
        // Second chunk must begin with a full word ("experience..."), never a sliced suffix like "rience..."
        assertTrue(chunks.get(1).getContent().startsWith("experience"));
    }
}
