package com.stockmentor.service;

import com.stockmentor.dto.AiAnalysisRequest;
import com.stockmentor.dto.AiAnalysisResponse;

public interface AiAnalysisService {

    // AI 분석
    AiAnalysisResponse analyze(Long userId, AiAnalysisRequest request);
}