package com.demo.ResumeAnalyer.service;

import com.demo.ResumeAnalyer.dto.JobMatchOpinion;
import com.demo.ResumeAnalyer.dto.PdfResponse;
import com.demo.ResumeAnalyer.dto.ResumeAnalysis;
import com.demo.ResumeAnalyer.dto.ResumeAssessmentResponse;
import com.demo.ResumeAnalyer.exception.InvalidAssessmentRequestException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ResumeAssessmentService {

    private final PdfService pdfService;
    private final GeminiAnalysisService geminiAnalysisService;

    public ResumeAssessmentService(PdfService pdfService, GeminiAnalysisService geminiAnalysisService) {
        this.pdfService = pdfService;
        this.geminiAnalysisService = geminiAnalysisService;
    }

    public ResumeAssessmentResponse assess(MultipartFile file, String jobDescription) {
        if (jobDescription == null || jobDescription.isBlank()) {
            throw new InvalidAssessmentRequestException("A job description is required for resume assessment.");
        }

        PdfResponse extractedPdf = pdfService.extractText(file);
        if (extractedPdf.getChunks() == null || extractedPdf.getChunks().isEmpty()) {
            throw new InvalidAssessmentRequestException("The PDF contains no readable resume text to assess.");
        }

        ResumeAnalysis resumeAnalysis = geminiAnalysisService.analyzeResume(extractedPdf.getChunks());
        JobMatchOpinion jobMatchOpinion =
                geminiAnalysisService.compareResumeToJob(resumeAnalysis, jobDescription.trim());
        return new ResumeAssessmentResponse(extractedPdf.getFileName(), resumeAnalysis, jobMatchOpinion);
    }
}
