package com.demo.ResumeAnalyer.Controller;

import com.demo.ResumeAnalyer.dto.PdfResponse;
import com.demo.ResumeAnalyer.dto.JobMatchOpinion;
import com.demo.ResumeAnalyer.dto.ResumeAnalysis;
import com.demo.ResumeAnalyer.dto.ResumeAssessmentResponse;
import com.demo.ResumeAnalyer.dto.TextChunk;
import com.demo.ResumeAnalyer.exception.GlobalExceptionHandler;
import com.demo.ResumeAnalyer.exception.InvalidPdfException;
import com.demo.ResumeAnalyer.service.PdfService;
import com.demo.ResumeAnalyer.service.ResumeAssessmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PdfControllerTest {

    private PdfService pdfService;
    private ResumeAssessmentService resumeAssessmentService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        pdfService = mock(PdfService.class);
        resumeAssessmentService = mock(ResumeAssessmentService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new PdfController(pdfService, resumeAssessmentService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void returnsExtractedPdfResponseOnValidUpload() throws Exception {
        PdfResponse stub = new PdfResponse(
                "resume.pdf",
                1,
                "Cleaned text",
                List.of(new TextChunk(1, 1, "General", "Cleaned text"))
        );
        when(pdfService.extractText(any())).thenReturn(stub);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "resume.pdf",
                "application/pdf",
                "%PDF-1.4\ncontent".getBytes()
        );

        mockMvc.perform(multipart("/api/pdf/extract").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").value("resume.pdf"))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.extractedText").value("Cleaned text"))
                .andExpect(jsonPath("$.chunks[0].section").value("General"));
    }

    @Test
    void returnsBadRequestJsonWhenServiceThrowsInvalidPdfException() throws Exception {
        when(pdfService.extractText(any()))
                .thenThrow(new InvalidPdfException("Only PDF files (.pdf) are supported."));

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "notes.txt",
                "text/plain",
                "hello".getBytes()
        );

        mockMvc.perform(multipart("/api/pdf/extract").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Only PDF files (.pdf) are supported."))
                .andExpect(jsonPath("$.path").value("/api/pdf/extract"));
    }

    @Test
    void returnsBadRequestJsonWhenFilePartIsMissing() throws Exception {
        mockMvc.perform(multipart("/api/pdf/extract"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Required multipart field 'file' is missing."));
    }

    @Test
    void returnsStructuredAssessmentForResumeAndJobDescription() throws Exception {
        ResumeAnalysis analysis = new ResumeAnalysis();
        analysis.setProfessionalSummary("Backend engineer with Java experience.");
        JobMatchOpinion opinion = new JobMatchOpinion();
        opinion.setMatchScore(82);
        opinion.setInterviewRecommendation("RECOMMEND");
        opinion.setMissingSkills(List.of("Kubernetes"));
        when(resumeAssessmentService.assess(any(), org.mockito.ArgumentMatchers.eq("Java engineer")))
                .thenReturn(new ResumeAssessmentResponse("resume.pdf", analysis, opinion));

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "resume.pdf",
                "application/pdf",
                "%PDF-1.4\ncontent".getBytes()
        );

        mockMvc.perform(multipart("/api/pdf/assess")
                        .file(file)
                        .param("jobDescription", "Java engineer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").value("resume.pdf"))
                .andExpect(jsonPath("$.resumeAnalysis.professionalSummary")
                        .value("Backend engineer with Java experience."))
                .andExpect(jsonPath("$.jobMatchOpinion.matchScore").value(82))
                .andExpect(jsonPath("$.jobMatchOpinion.interviewRecommendation").value("RECOMMEND"))
                .andExpect(jsonPath("$.jobMatchOpinion.missingSkills[0]").value("Kubernetes"));
    }

    @Test
    void returnsBadRequestWhenJobDescriptionIsMissing() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "resume.pdf",
                "application/pdf",
                "%PDF-1.4\ncontent".getBytes()
        );

        mockMvc.perform(multipart("/api/pdf/assess").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Required request parameter 'jobDescription' is missing."));
    }
}
