package com.stockmentor.dto;

import com.stockmentor.entity.AnalysisType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class AiAnalysisRequest {
    @NotBlank(message = "종목 코드는 필수입니다.")
    private String stockCode;

    @NotNull(message = "분석 유형은 필수입니다.")
    private AnalysisType analysisType;

    private Long investmentAmount;
}
