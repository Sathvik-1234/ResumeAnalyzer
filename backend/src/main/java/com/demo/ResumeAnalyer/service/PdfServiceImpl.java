
package com.demo.ResumeAnalyer.service;

import com.demo.ResumeAnalyer.dto.PdfResponse;
import com.demo.ResumeAnalyer.dto.PageText;
import com.demo.ResumeAnalyer.dto.DocumentSection;
import com.demo.ResumeAnalyer.dto.TextChunk;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class PdfServiceImpl implements PdfService {

    private final TextCleaningService cleaningService;
    private final DocumentStructureService structureService;
    private final TextChunkingService chunkingService;

    public PdfServiceImpl(
            TextCleaningService cleaningService,
            DocumentStructureService structureService,
            TextChunkingService chunkingService) {

        this.cleaningService = cleaningService;
        this.structureService = structureService;
        this.chunkingService = chunkingService;
    }

    @Override
    public PdfResponse extractText(MultipartFile file)
            throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IOException("No PDF file was uploaded");
        }

        List<PageText> pages = new ArrayList<>();
        StringBuilder fullText = new StringBuilder();

        // Load PDF
        try (PDDocument document =
                     Loader.loadPDF(file.getBytes())) {

            PDFTextStripper stripper = new PDFTextStripper();

            int totalPages = document.getNumberOfPages();

            // Extract text page by page
            for (int i = 1; i <= totalPages; i++) {

                stripper.setStartPage(i);
                stripper.setEndPage(i);

                String pageText = stripper.getText(document);

                // Clean individual page
                pageText = cleaningService.cleanText(pageText);

                // Store page content with page number
                pages.add(new PageText(i, pageText));

                fullText.append(pageText).append("\n");
            }

            // Identify document sections
            List<DocumentSection> sections =
                    structureService.identifySections(pages);

            // Generate text chunks
            List<TextChunk> chunks =
                    chunkingService.createChunks(sections);

            // Return complete response
            return new PdfResponse(
                    file.getOriginalFilename(),
                    totalPages,
                    fullText.toString().trim(),
                    chunks
            );
        }
    }
}
