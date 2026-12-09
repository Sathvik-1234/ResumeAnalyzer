package com.demo.ResumeAnalyer.service;

import com.demo.ResumeAnalyer.dto.PdfResponse;
import org.springframework.web.multipart.MultipartFile;

public interface PdfService {

    PdfResponse extractText(MultipartFile file) throws Exception;
}
