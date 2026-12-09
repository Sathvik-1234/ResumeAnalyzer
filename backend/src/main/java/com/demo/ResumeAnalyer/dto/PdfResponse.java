
package com.demo.ResumeAnalyer.dto;

import java.util.List;

public class PdfResponse {

    private String fileName;
    private int totalPages;
    private String extractedText;
    private List<TextChunk> chunks;

    public PdfResponse(
            String fileName,
            int totalPages,
            String extractedText,
            List<TextChunk> chunks) {

        this.fileName = fileName;
        this.totalPages = totalPages;
        this.extractedText = extractedText;
        this.chunks = chunks;
    }

    public String getFileName() {
        return fileName;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public String getExtractedText() {
        return extractedText;
    }

    public List<TextChunk> getChunks() {
        return chunks;
    }
}
