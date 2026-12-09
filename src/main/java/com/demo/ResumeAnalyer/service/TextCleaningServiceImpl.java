package com.demo.ResumeAnalyer.service;

import com.demo.ResumeAnalyer.ServiceInterface.TextCleaningService;
import org.springframework.stereotype.Service;

import java.text.Normalizer;

@Service
public class TextCleaningServiceImpl implements TextCleaningService {
    @Override
    public String cleanText(String text) {

        if (text == null || text.isBlank()) {
            return "";
        }

        // Unicode normalization
        text = Normalizer.normalize(
                text, Normalizer.Form.NFKC
        );

        // Normalize line endings
        text = text.replace("\r\n", "\n")
                .replace("\r", "\n");

        // Remove unwanted control characters
        text = text.replaceAll("[\\p{Cc}&&[^\\n\\t]]", "");

        // Remove trailing whitespace
        text = text.replaceAll("(?m)[\\t ]+$", "");

        // Normalize multiple spaces (not newlines)
        text = text.replaceAll("[\\t ]{2,}", " ");

        // Remove spaces before punctuation
        text = text.replaceAll("\\s+([,.;:])", "$1");

        // Remove duplicate colons
        text = text.replaceAll(":{2,}", ":");

        // Reduce excessive blank lines
        text = text.replaceAll("\\n{3,}", "\n\n");

        return text.trim();
    }
}
