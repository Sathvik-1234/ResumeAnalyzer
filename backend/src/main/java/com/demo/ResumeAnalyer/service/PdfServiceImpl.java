package com.demo.ResumeAnalyer.service;

import com.demo.ResumeAnalyer.dto.DocumentSection;
import com.demo.ResumeAnalyer.dto.PageText;
import com.demo.ResumeAnalyer.dto.PdfResponse;
import com.demo.ResumeAnalyer.dto.TextChunk;
import com.demo.ResumeAnalyer.exception.InvalidPdfException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class PdfServiceImpl implements PdfService {

    private static final int HEADER_INSPECTION_BYTES = 1024;
    private static final String PDF_MAGIC_HEADER = "%PDF-";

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
    public PdfResponse extractText(MultipartFile file) {
        byte[] bytes = validateAndReadPdfBytes(file);

        List<PageText> pages = new ArrayList<>();
        StringBuilder fullText = new StringBuilder();

        try (PDDocument document = Loader.loadPDF(bytes)) {

            int totalPages = document.getNumberOfPages();
            if (totalPages == 0) {
                throw new InvalidPdfException("The uploaded PDF contains no pages.");
            }

            PDFTextStripper stripper = new PDFTextStripper();

            for (int i = 1; i <= totalPages; i++) {
                stripper.setStartPage(i);
                stripper.setEndPage(i);

                String pageText = cleaningService.cleanText(stripper.getText(document));
                pages.add(new PageText(i, pageText));
                fullText.append(pageText).append("\n");
            }

            List<DocumentSection> sections = structureService.identifySections(pages);
            List<TextChunk> chunks = chunkingService.createChunks(sections);

            return new PdfResponse(
                    file.getOriginalFilename(),
                    totalPages,
                    fullText.toString().trim(),
                    chunks
            );
        } catch (InvalidPdfException ex) {
            throw ex;
        } catch (IOException ex) {
            throw new InvalidPdfException(
                    "Unable to read PDF file. It may be corrupted or password-protected.",
                    ex
            );
        }
    }

    private byte[] validateAndReadPdfBytes(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidPdfException("No PDF file was uploaded.");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename != null && !originalFilename.isBlank()
                && !originalFilename.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new InvalidPdfException("Only PDF files (.pdf) are supported.");
        }

        String contentType = file.getContentType();
        if (contentType != null && !contentType.isBlank()
                && !contentType.equalsIgnoreCase("application/pdf")
                && !contentType.equalsIgnoreCase("application/x-pdf")
                && !contentType.equalsIgnoreCase("application/octet-stream")) {
            throw new InvalidPdfException("Invalid content type '" + contentType + "'. Only PDF files are supported.");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException ex) {
            throw new InvalidPdfException("Failed to read uploaded file.", ex);
        }

        if (!hasPdfHeader(bytes)) {
            throw new InvalidPdfException("Uploaded file is not a valid PDF document.");
        }

        return bytes;
    }

    private boolean hasPdfHeader(byte[] bytes) {
        if (bytes == null || bytes.length < PDF_MAGIC_HEADER.length()) {
            return false;
        }
        int limit = Math.min(bytes.length, HEADER_INSPECTION_BYTES);
        String header = new String(bytes, 0, limit, StandardCharsets.US_ASCII);
        return header.contains(PDF_MAGIC_HEADER);
    }
}
