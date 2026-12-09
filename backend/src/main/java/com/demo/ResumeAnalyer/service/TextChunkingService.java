package com.demo.ResumeAnalyer.service;

import com.demo.ResumeAnalyer.dto.DocumentSection;
import com.demo.ResumeAnalyer.dto.TextChunk;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TextChunkingService {

    private static final int CHUNK_SIZE = 1000;
    private static final int CHUNK_OVERLAP = 150;

    private static final String[] SEPARATORS = {
            "\n\n", "\n", ". ", " ", ""
    };

    public List<TextChunk> createChunks(
            List<DocumentSection> sections) {

        List<TextChunk> chunks = new ArrayList<>();

        int chunkId = 1;

        for (DocumentSection section : sections) {

            List<String> pieces = new ArrayList<>();

            splitRecursively(
                    section.getContent(), 0, pieces
            );

            StringBuilder current = new StringBuilder();

            for (String piece : pieces) {

                if (current.length() + piece.length() > CHUNK_SIZE
                        && !current.isEmpty()) {

                    String content = current.toString().trim();

                    if (!content.isEmpty()) {
                        chunks.add(new TextChunk(
                                chunkId++,
                                section.getPageNumber(),
                                section.getSectionName(),
                                content
                        ));
                    }

                    // Carry previous context into next chunk
                    int overlapLength = Math.min(
                            CHUNK_OVERLAP,
                            CHUNK_SIZE - piece.length()
                    );

                    String overlap = current.substring(
                            Math.max(0, current.length() - overlapLength)
                    );

                    current = new StringBuilder(overlap);
                }

                current.append(piece);
            }

            if (!current.isEmpty()) {

                String content = current.toString().trim();

                if (!content.isEmpty()) {
                    chunks.add(new TextChunk(
                            chunkId++,
                            section.getPageNumber(),
                            section.getSectionName(),
                            content
                    ));
                }
            }
        }

        return chunks;
    }

    private void splitRecursively(
            String text, int separatorIndex,
            List<String> result) {

        if (text.isBlank()) {
            return;
        }

        if (text.length() <= CHUNK_SIZE) {
            result.add(text);
            return;
        }

        if (separatorIndex >= SEPARATORS.length) {
            // Last resort: split into individual characters
            for (int i = 0; i < text.length(); i += CHUNK_SIZE) {
                result.add(text.substring(
                        i, Math.min(i + CHUNK_SIZE, text.length())
                ));
            }
            return;
        }

        String separator = SEPARATORS[separatorIndex];

        if (separator.isEmpty()) {
            splitRecursively(text, separatorIndex + 1, result);
            return;
        }

        String[] parts = text.split(
                java.util.regex.Pattern.quote(separator), -1
        );

        if (parts.length == 1) {
            splitRecursively(text, separatorIndex + 1, result);
            return;
        }

        for (int i = 0; i < parts.length; i++) {

            String part = parts[i];

            if (i < parts.length - 1) {
                part += separator;
            }

            splitRecursively(
                    part, separatorIndex + 1, result
            );
        }
    }
}
