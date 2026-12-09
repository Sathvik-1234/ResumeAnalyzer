package com.demo.ResumeAnalyer.service;

import java.util.*;
import com.demo.ResumeAnalyer.dto.*;
import org.springframework.stereotype.Service;

@Service
public class DocumentStructureService {
    private final Set<String> headings=Set.of(
            "education",
            "projects",
            "skills",
            "experience",
            "certifications",
            "achievements",
            "publications",
            "declaration",
            "summary",
            "professional experience"
    );
    public List<DocumentSection> identifySections(
            List<PageText> pages) {

        List<DocumentSection> sections = new ArrayList<>();

        String currentSection = "General";

        for (PageText page : pages) {

            StringBuilder content = new StringBuilder();

            String[] lines = page.getContent().split("\\n");

            for (String line : lines) {

                String trimmed = line.trim();

                if (trimmed.isEmpty()) {
                    continue;
                }

                String normalized = trimmed.toLowerCase()
                        .replace(":", "");

                if (headings.contains(normalized)) {

                    if (!content.isEmpty()) {
                        sections.add(new DocumentSection(
                                page.getPageNumber(),
                                currentSection,
                                content.toString().trim()
                        ));
                        content.setLength(0);
                    }

                    currentSection = trimmed;

                } else {
                    content.append(trimmed).append("\n");
                }
            }

            if (!content.isEmpty()) {
                sections.add(new DocumentSection(
                        page.getPageNumber(),
                        currentSection,
                        content.toString().trim()
                ));
            }
        }

        return sections;
    }
}
