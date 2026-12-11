package com.demo.ResumeAnalyer.service;

import com.demo.ResumeAnalyer.dto.PdfResponse;
import com.demo.ResumeAnalyer.exception.InvalidPdfException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PdfServiceImplTest {

    private final PdfServiceImpl pdfService = new PdfServiceImpl(
            new TextCleaningServiceImpl(),
            new DocumentStructureService(),
            new TextChunkingService()
    );

    @Test
    void extractsCleansAndChunksValidPdf() throws Exception {
        byte[] pdfBytes = createSinglePagePdf(
                "John Doe",
                "Technical Skills",
                "Java, Spring Boot, React"
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "resume.pdf",
                "application/pdf",
                pdfBytes
        );

        PdfResponse response = pdfService.extractText(file);

        assertEquals("resume.pdf", response.getFileName());
        assertEquals(1, response.getTotalPages());
        assertTrue(response.getExtractedText().contains("John Doe"));
        assertFalse(response.getChunks().isEmpty());
        assertEquals("Technical Skills", response.getChunks().get(1).getSection());
    }

    @Test
    void rejectsEmptyFile() {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "empty.pdf",
                "application/pdf",
                new byte[0]
        );

        assertThrows(InvalidPdfException.class, () -> pdfService.extractText(emptyFile));
    }

    @Test
    void rejectsNonPdfExtension() {
        MockMultipartFile textFile = new MockMultipartFile(
                "file",
                "resume.txt",
                "text/plain",
                "hello".getBytes(StandardCharsets.UTF_8)
        );

        assertThrows(InvalidPdfException.class, () -> pdfService.extractText(textFile));
    }

    @Test
    void rejectsFakePdfWithoutPdfHeader() {
        MockMultipartFile fakePdf = new MockMultipartFile(
                "file",
                "fake.pdf",
                "application/pdf",
                "Not actually a PDF".getBytes(StandardCharsets.UTF_8)
        );

        assertThrows(InvalidPdfException.class, () -> pdfService.extractText(fakePdf));
    }

    private byte[] createSinglePagePdf(String... lines) throws Exception {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.beginText();
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                content.newLineAtOffset(50, 750);
                for (String line : lines) {
                    content.showText(line);
                    content.newLineAtOffset(0, -18);
                }
                content.endText();
            }

            document.save(out);
            return out.toByteArray();
        }
    }
}
