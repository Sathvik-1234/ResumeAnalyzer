package com.demo.ResumeAnalyer.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TextCleaningServiceImplTest {

    private final TextCleaningServiceImpl cleaningService = new TextCleaningServiceImpl();

    @Test
    void returnsEmptyStringForNullOrBlank() {
        assertEquals("", cleaningService.cleanText(null));
        assertEquals("", cleaningService.cleanText("   \n\t  "));
    }

    @Test
    void joinsHyphenatedLineBreaksInsideWords() {
        String raw = "Built agricul-\ntural recommen-\n dations and predic-\r\ntions.";
        String cleaned = cleaningService.cleanText(raw);

        assertEquals("Built agricultural recommendations and predictions.", cleaned);
    }

    @Test
    void preservesBulletHyphensAndLineStructure() {
        String raw = "Projects\n- Built REST API\n- Deployed service";
        String cleaned = cleaningService.cleanText(raw);

        assertEquals("Projects\n- Built REST API\n- Deployed service", cleaned);
    }

    @Test
    void normalizesUnicodeControlCharsPunctuationAndBlankLines() {
        String raw = "  ﬁle\u0007  name  : :  value ,  item ;\n\n\n\nNext   line  ";
        String cleaned = cleaningService.cleanText(raw);

        assertEquals("file name: value, item;\n\nNext line", cleaned);
    }
}
