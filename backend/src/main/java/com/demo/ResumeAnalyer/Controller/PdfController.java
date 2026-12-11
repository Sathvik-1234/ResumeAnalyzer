package com.demo.ResumeAnalyer.Controller;

import com.demo.ResumeAnalyer.dto.PdfResponse;
import com.demo.ResumeAnalyer.dto.ResumeAssessmentResponse;
import com.demo.ResumeAnalyer.service.PdfService;
import com.demo.ResumeAnalyer.service.ResumeAssessmentService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/pdf")
@CrossOrigin("*")
public class PdfController {
    private final PdfService pdfService;
    private final ResumeAssessmentService resumeAssessmentService;

    public PdfController(PdfService pdfService, ResumeAssessmentService resumeAssessmentService) {
        this.pdfService = pdfService;
        this.resumeAssessmentService = resumeAssessmentService;
    }

    @PostMapping(value = "/extract", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PdfResponse extractText(@RequestParam("file") MultipartFile file) {
        return pdfService.extractText(file);
    }

    @PostMapping(value = "/assess", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResumeAssessmentResponse assessResume(
            @RequestParam("file") MultipartFile file,
            @RequestParam("jobDescription") String jobDescription) {
        return resumeAssessmentService.assess(file, jobDescription);
    }
}
