package com.demo.ResumeAnalyer.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DocumentSection {
    private int pageNumber;
    private String sectionName;
    private String content;

    public DocumentSection(int pageNumber, String sectionName, String content) {
        this.pageNumber = pageNumber;
        this.sectionName = sectionName;
        this.content = content;
    }
}
