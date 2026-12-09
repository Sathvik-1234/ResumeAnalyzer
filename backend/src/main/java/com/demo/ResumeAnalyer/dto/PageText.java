package com.demo.ResumeAnalyer.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PageText {
    private int pageNumber;
    private String content;

    public PageText(int pageNumber, String content) {
        this.pageNumber = pageNumber;
        this.content = content;
    }
}
