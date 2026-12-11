package com.demo.ResumeAnalyer.service;

import com.demo.ResumeAnalyer.dto.DocumentSection;
import com.demo.ResumeAnalyer.dto.PageText;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class DocumentStructureService {

    private static final Pattern BULLET_PREFIX = Pattern.compile("^[•\\-*▪◦–—]\\s+.*");

    private static final Set<String> HEADINGS = Set.of(
            "summary",
            "professional summary",
            "career summary",
            "executive summary",
            "profile",
            "about me",
            "objective",
            "career objective",
            "education",
            "academic background",
            "academic qualifications",
            "qualifications",
            "experience",
            "work experience",
            "professional experience",
            "employment history",
            "work history",
            "relevant experience",
            "internship",
            "internships",
            "projects",
            "personal projects",
            "academic projects",
            "key projects",
            "notable projects",
            "selected projects",
            "major projects",
            "skills",
            "technical skills",
            "core competencies",
            "key skills",
            "personal skills",
            "soft skills",
            "skills and tools",
            "technologies",
            "tools and technologies",
            "certifications",
            "certificates",
            "licenses and certifications",
            "courses and certifications",
            "achievements",
            "awards",
            "honors and awards",
            "awards and achievements",
            "accomplishments",
            "publications",
            "research and publications",
            "papers",
            "extracurricular activities",
            "activities",
            "volunteer experience",
            "volunteering",
            "leadership",
            "declaration",
            "languages",
            "interests",
            "hobbies"
    );

    public List<DocumentSection> identifySections(List<PageText> pages) {

        List<DocumentSection> sections = new ArrayList<>();
        String currentSection = "General";

        for (PageText page : pages) {

            StringBuilder content = new StringBuilder();
            String[] lines = page.getContent().split("\\n");

            for (String line : lines) {

                String trimmed = line.trim();

                if (trimmed.isEmpty()) {
                    // Preserve blank line separators inside section content for downstream chunking
                    if (!content.isEmpty() && !content.toString().endsWith("\n\n")) {
                        content.append("\n");
                    }
                    continue;
                }

                if (isHeading(trimmed)) {
                    if (!content.isEmpty()) {
                        String sectionBody = content.toString().trim();
                        if (!sectionBody.isEmpty()) {
                            sections.add(new DocumentSection(
                                    page.getPageNumber(),
                                    currentSection,
                                    sectionBody
                            ));
                        }
                        content.setLength(0);
                    }

                    currentSection = cleanHeadingLabel(trimmed);
                } else {
                    content.append(trimmed).append("\n");
                }
            }

            if (!content.isEmpty()) {
                String sectionBody = content.toString().trim();
                if (!sectionBody.isEmpty()) {
                    sections.add(new DocumentSection(
                            page.getPageNumber(),
                            currentSection,
                            sectionBody
                    ));
                }
            }
        }

        return sections;
    }

    private boolean isHeading(String trimmedLine) {
        if (BULLET_PREFIX.matcher(trimmedLine).matches() || trimmedLine.endsWith(".")) {
            return false;
        }

        String normalized = trimmedLine
                .replaceAll("[:\\-–—]+$", "")
                .replaceAll("\\s*&\\s*", " and ")
                .replaceAll("\\s+", " ")
                .trim()
                .toLowerCase();

        return HEADINGS.contains(normalized);
    }

    private String cleanHeadingLabel(String trimmedLine) {
        String cleaned = trimmedLine.replaceAll("[:\\-–—]+$", "").trim();
        return cleaned.isEmpty() ? trimmedLine : cleaned;
    }
}
