package com.demo.ResumeAnalyer.service;

import com.demo.ResumeAnalyer.dto.DocumentSection;
import com.demo.ResumeAnalyer.dto.TextChunk;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class TextChunkingService {

    static final int CHUNK_SIZE = 1000;
    static final int CHUNK_OVERLAP = 150;
    static final int MAX_ATOMIC_ENTRY_SIZE = 1800;

    private static final String[] SEPARATORS = {
            "\n\n", "\n", ". ", " ", ""
    };

    private static final Pattern BULLET_LINE = Pattern.compile("^[•\\-*▪◦–—]\\s+.*|^\\d+[.)]\\s+.*");
    private static final Pattern SENTENCE_END = Pattern.compile(".*[.!?)]\\s*$");

    public List<TextChunk> createChunks(List<DocumentSection> sections) {

        List<TextChunk> chunks = new ArrayList<>();
        int chunkId = 1;

        for (DocumentSection section : sections) {
            if (section.getContent() == null || section.getContent().isBlank()) {
                continue;
            }

            boolean structuredSection = isStructuredEntrySection(section.getSectionName());
            List<String> entries = extractLogicalEntries(section.getContent(), structuredSection);
            StringBuilder current = new StringBuilder();

            for (String entry : entries) {
                String trimmedEntry = entry.trim();
                if (trimmedEntry.isEmpty()) {
                    continue;
                }

                int atomicLimit = structuredSection ? MAX_ATOMIC_ENTRY_SIZE : CHUNK_SIZE;

                if (trimmedEntry.length() <= atomicLimit) {
                    String separator = current.isEmpty() ? "" : "\n\n";
                    if (!current.isEmpty()
                            && (structuredSection
                            || current.length() + separator.length() + trimmedEntry.length() > CHUNK_SIZE)) {
                        chunkId = addChunk(chunks, chunkId, section, current.toString());
                        current.setLength(0);
                        separator = "";
                    }
                    current.append(separator).append(trimmedEntry);
                } else {
                    if (!current.isEmpty()) {
                        chunkId = addChunk(chunks, chunkId, section, current.toString());
                        current.setLength(0);
                    }
                    chunkId = chunkOversizedEntry(trimmedEntry, section, chunks, chunkId);
                }
            }

            if (!current.isEmpty()) {
                chunkId = addChunk(chunks, chunkId, section, current.toString());
            }
        }

        return chunks;
    }

    private int chunkOversizedEntry(
            String entry,
            DocumentSection section,
            List<TextChunk> chunks,
            int chunkId) {

        List<String> pieces = new ArrayList<>();
        splitRecursively(entry, 0, pieces);

        StringBuilder current = new StringBuilder();

        for (String piece : pieces) {
            if (current.length() + piece.length() > CHUNK_SIZE && !current.isEmpty()) {
                chunkId = addChunk(chunks, chunkId, section, current.toString());

                int overlapBudget = Math.min(CHUNK_OVERLAP, Math.max(0, CHUNK_SIZE - piece.length()));
                String overlap = extractWordAlignedOverlap(current.toString(), overlapBudget);
                current = new StringBuilder(overlap);
            }
            current.append(piece);
        }

        if (!current.isEmpty()) {
            chunkId = addChunk(chunks, chunkId, section, current.toString());
        }

        return chunkId;
    }

    private int addChunk(
            List<TextChunk> chunks,
            int chunkId,
            DocumentSection section,
            String rawContent) {

        String content = rawContent.trim();
        if (!content.isEmpty()) {
            chunks.add(new TextChunk(
                    chunkId++,
                    section.getPageNumber(),
                    section.getSectionName(),
                    content
            ));
        }
        return chunkId;
    }

    private List<String> extractLogicalEntries(String content, boolean structuredSection) {
        String[] blocks = content.split("\\n{2,}");
        List<String> entries = new ArrayList<>();

        for (String block : blocks) {
            String trimmed = block.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (structuredSection) {
                entries.addAll(splitStructuredBlockIntoEntries(trimmed));
            } else {
                entries.add(trimmed);
            }
        }
        return entries;
    }

    private List<String> splitStructuredBlockIntoEntries(String block) {
        String[] lines = block.split("\\n");
        List<String> entries = new ArrayList<>();
        StringBuilder currentEntry = new StringBuilder();
        boolean seenBullet = false;

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) {
                continue;
            }

            boolean isBullet = isBulletLine(line);
            boolean nextIsBullet = (i + 1 < lines.length) && isBulletLine(lines[i + 1].trim());
            String prevLine = lastNonEmptyLine(currentEntry);

            if (!isBullet && seenBullet && looksLikeNewEntryHeader(line, prevLine, nextIsBullet)) {
                entries.add(currentEntry.toString().trim());
                currentEntry.setLength(0);
                seenBullet = false;
            }

            if (!currentEntry.isEmpty()) {
                currentEntry.append("\n");
            }
            currentEntry.append(line);

            if (isBullet) {
                seenBullet = true;
            }
        }

        if (!currentEntry.isEmpty()) {
            entries.add(currentEntry.toString().trim());
        }

        return entries;
    }

    private boolean looksLikeNewEntryHeader(String line, String prevLine, boolean nextIsBullet) {
        if (line.isEmpty()) {
            return false;
        }
        char first = line.charAt(0);
        if (!Character.isUpperCase(first) && !Character.isDigit(first)) {
            return false;
        }
        boolean prevEndedSentence = prevLine != null && SENTENCE_END.matcher(prevLine).matches();
        return prevEndedSentence || (nextIsBullet && line.length() <= 120);
    }

    private String lastNonEmptyLine(StringBuilder sb) {
        if (sb.isEmpty()) {
            return null;
        }
        int lastNewline = sb.lastIndexOf("\n");
        return lastNewline >= 0 ? sb.substring(lastNewline + 1) : sb.toString();
    }

    private boolean isBulletLine(String line) {
        return BULLET_LINE.matcher(line).matches();
    }

    private boolean isStructuredEntrySection(String sectionName) {
        if (sectionName == null) {
            return false;
        }
        String lower = sectionName.toLowerCase();
        return lower.contains("project")
                || lower.contains("experience")
                || lower.contains("internship")
                || lower.contains("employment")
                || lower.contains("work history")
                || lower.contains("publication")
                || lower.contains("achievement")
                || lower.contains("award")
                || lower.contains("certification")
                || lower.contains("education");
    }

    static String extractWordAlignedOverlap(String text, int maxOverlap) {
        if (maxOverlap <= 0 || text.isEmpty()) {
            return "";
        }
        if (text.length() <= maxOverlap) {
            return text;
        }

        int start = text.length() - maxOverlap;

        // If we landed inside a word, advance past the partial word to the next word boundary
        if (start > 0
                && !Character.isWhitespace(text.charAt(start - 1))
                && !Character.isWhitespace(text.charAt(start))) {
            while (start < text.length() && !Character.isWhitespace(text.charAt(start))) {
                start++;
            }
        }

        while (start < text.length() && Character.isWhitespace(text.charAt(start))) {
            start++;
        }

        return start < text.length() ? text.substring(start) : "";
    }

    private void splitRecursively(
            String text,
            int separatorIndex,
            List<String> result) {

        if (text.isBlank()) {
            return;
        }

        if (text.length() <= CHUNK_SIZE) {
            result.add(text);
            return;
        }

        if (separatorIndex >= SEPARATORS.length) {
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

        String[] parts = text.split(Pattern.quote(separator), -1);

        if (parts.length == 1) {
            splitRecursively(text, separatorIndex + 1, result);
            return;
        }

        for (int i = 0; i < parts.length; i++) {
            String part = parts[i];
            if (i < parts.length - 1) {
                part += separator;
            }
            splitRecursively(part, separatorIndex + 1, result);
        }
    }
}
