package com.stockmentor.dto;

import com.stockmentor.entity.AnalysisType;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder(access = AccessLevel.PRIVATE)
public class AiAnalysisResponse {
    private AnalysisType analysisType;
    private String content;
    private int remainingCount;

    public static AiAnalysisResponse of(AnalysisType analysisType, String content, int remainingCount) {
        return AiAnalysisResponse.builder()
                .analysisType(analysisType)
                .content(content)
                .remainingCount(remainingCount)
                .build();
    }
}
