package com.demo.ResumeAnalyer.ServiceInterface;

import com.demo.ResumeAnalyer.dto.PdfResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface PdfService {

    PdfResponse extractText(MultipartFile file) throws Exception;
}
