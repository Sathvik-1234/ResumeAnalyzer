package com.demo.ResumeAnalyer.service;

import com.demo.ResumeAnalyer.dto.DocumentSection;
import com.demo.ResumeAnalyer.dto.PageText;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocumentStructureServiceTest {

    private final DocumentStructureService structureService = new DocumentStructureService();

    @Test
    void detectsExpandedHeadingsAndPreservesBlankLines() {
        List<PageText> pages = List.of(
                new PageText(1, """
                        Sathvik
                        sathvik@example.com

                        Professional Summary:
                        Backend developer.

                        Technical Skills
                        Java, Spring Boot

                        Academic Projects
                        Project One
                        • Built API

                        Project Two
                        • Built UI

                        Personal Skills
                        Communication
                        """)
        );

        List<DocumentSection> sections = structureService.identifySections(pages);

        assertEquals(5, sections.size());
        assertEquals("General", sections.get(0).getSectionName());
        assertEquals("Professional Summary", sections.get(1).getSectionName());
        assertEquals("Technical Skills", sections.get(2).getSectionName());
        assertEquals("Academic Projects", sections.get(3).getSectionName());
        assertTrue(sections.get(3).getContent().contains("Project One\n• Built API\n\nProject Two"));
        assertEquals("Personal Skills", sections.get(4).getSectionName());
    }

    @Test
    void ignoresBulletsAndSentencesContainingSectionKeywords() {
        List<PageText> pages = List.of(
                new PageText(1, """
                        Experience
                        • Built projects in Java.
                        I gained strong skills.
                        """)
        );

        List<DocumentSection> sections = structureService.identifySections(pages);

        assertEquals(1, sections.size());
        assertEquals("Experience", sections.get(0).getSectionName());
        assertTrue(sections.get(0).getContent().contains("Built projects in Java."));
        assertTrue(sections.get(0).getContent().contains("I gained strong skills."));
    }

    @Test
    void carriesActiveSectionAcrossPageBoundaries() {
        List<PageText> pages = List.of(
                new PageText(1, "Work Experience\nRole 1"),
                new PageText(2, "Role 2 continued\nEducation\nB.Tech")
        );

        List<DocumentSection> sections = structureService.identifySections(pages);

        assertEquals(3, sections.size());
        assertEquals("Work Experience", sections.get(0).getSectionName());
        assertEquals(1, sections.get(0).getPageNumber());

        assertEquals("Work Experience", sections.get(1).getSectionName());
        assertEquals(2, sections.get(1).getPageNumber());

        assertEquals("Education", sections.get(2).getSectionName());
        assertEquals(2, sections.get(2).getPageNumber());
    }
}
