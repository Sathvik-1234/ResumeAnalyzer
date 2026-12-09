package com.demo.ResumeAnalyer.service;

import com.demo.ResumeAnalyer.ServiceInterface.PdfService;
import com.demo.ResumeAnalyer.ServiceInterface.TextCleaningService;
import com.demo.ResumeAnalyer.dto.PdfResponse;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
@Service
public class PdfServiceImpl implements PdfService {
    private final TextCleaningService cleaningService;

    public PdfServiceImpl(TextCleaningService cleaningService) {
        this.cleaningService = cleaningService;
    }
    @Override
    public PdfResponse extractText(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IOException("No PDF file was uploaded");
        }

        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper pdfStripper = new PDFTextStripper();
            String extractedText = pdfStripper.getText(document);
            extractedText = cleaningService.cleanText(extractedText);
            int totalPages = document.getNumberOfPages();
            return new PdfResponse(file.getOriginalFilename(), totalPages, extractedText);
        }
    }
}
