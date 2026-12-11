package com.demo.ResumeAnalyer.service;

import org.springframework.stereotype.Service;

import java.text.Normalizer;

@Service
public class TextCleaningServiceImpl implements TextCleaningService {
    @Override
    public String cleanText(String text) {

        if (text == null || text.isBlank()) {
            return "";
        }

        // Unicode normalization (also unfolds ligatures such as ﬁ/ﬂ)
        text = Normalizer.normalize(
                text, Normalizer.Form.NFKC
        );

        // Normalize line endings
        text = text.replace("\r\n", "\n")
                .replace("\r", "\n");

        // Join words hyphenated across line breaks (e.g. "agricul-\ntural" -> "agricultural")
        text = text.replaceAll("([\\p{L}])[\\-\\u00AD]\\s*\\n\\s*([\\p{L}])", "$1$2");

        // Strip any remaining invisible soft hyphens
        text = text.replace("\u00AD", "");

        // Remove unwanted control characters (keep newlines and tabs)
        text = text.replaceAll("[\\p{Cc}&&[^\\n\\t]]", "");

        // Remove leading and trailing horizontal whitespace per line
        text = text.replaceAll("(?m)^[\\t ]+", "");
        text = text.replaceAll("(?m)[\\t ]+$", "");

        // Normalize multiple horizontal spaces/tabs (not newlines)
        text = text.replaceAll("[\\t ]{2,}", " ");

        // Remove horizontal spaces before common punctuation
        text = text.replaceAll("[\\t ]+([,.;:])", "$1");

        // Remove duplicate colons
        text = text.replaceAll(":{2,}", ":");

        // Reduce excessive blank lines
        text = text.replaceAll("\\n{3,}", "\n\n");

        return text.trim();
    }
}
