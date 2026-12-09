package com.demo.ResumeAnalyer.Controller;


import com.demo.ResumeAnalyer.ServiceInterface.PdfService;
import com.demo.ResumeAnalyer.dto.PdfResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/pdf")
@CrossOrigin("*")
public class PdfController {
    private final PdfService pdfService;

    public PdfController(PdfService pdfService) {
        this.pdfService = pdfService;
    }
    @PostMapping("/extract")
    public PdfResponse extractText(@RequestParam("file") MultipartFile file) throws Exception {
        return pdfService.extractText(file);
    }
}
