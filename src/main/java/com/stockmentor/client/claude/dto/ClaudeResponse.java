package com.stockmentor.client.claude.dto;

import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class ClaudeResponse {

    private List<ContentBlock> content;

    public String getTextContent() {
        if (content == null || content.isEmpty()) return "";
        return content.stream()
                .filter(block -> "text".equals(block.getType()))
                .map(ContentBlock::getText)
                .findFirst()
                .orElse("");
    }

    @Getter
    @NoArgsConstructor
    public static class ContentBlock {
        private String type;
        private String text;
    }
}