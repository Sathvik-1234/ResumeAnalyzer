package com.demo.ResumeAnalyer.dto;

public class PdfResponse {
    private String fileName;
    private int totalPages;
    private String extractedText;

    public PdfResponse(String fileName, int totalPages, String extractedText) {
        this.fileName = fileName;
        this.totalPages = totalPages;
        this.extractedText = extractedText;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public String getExtractedText() {
        return extractedText;
    }

    public void setExtractedText(String extractedText) {
        this.extractedText = extractedText;
    }
}
