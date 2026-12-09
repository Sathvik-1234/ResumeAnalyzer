package com.demo.ResumeAnalyer.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TextChunk {
    private int chunkId;
    private int pageNumber;
    private String section;
    private String content;

    public TextChunk(int chunkId, int pageNumber, String section, String content) {
        this.chunkId = chunkId;
        this.pageNumber = pageNumber;
        this.section = section;
        this.content = content;
    }


}
