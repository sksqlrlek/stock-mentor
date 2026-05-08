package com.stockmentor.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stockmentor.client.NaverNewsClient;
import com.stockmentor.client.claude.ClaudeApiClient;
import com.stockmentor.dto.AiAnalysisRequest;
import com.stockmentor.dto.AiAnalysisResponse;
import com.stockmentor.dto.NewsResponse;
import com.stockmentor.dto.StockIndicatorResponse;
import com.stockmentor.dto.StockInfoResponse;
import com.stockmentor.entity.AnalysisType;
import com.stockmentor.entity.User;
import com.stockmentor.exception.BusinessException;
import com.stockmentor.exception.ErrorCode;
import com.stockmentor.repository.UserRepository;
import com.stockmentor.util.prompt.PromptBuilder;
import com.stockmentor.util.prompt.PromptContext;
import com.stockmentor.util.prompt.RiskPromptBuilder;
import com.stockmentor.util.prompt.StrategyPromptBuilder;
import com.stockmentor.util.prompt.SummaryPromptBuilder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AiAnalysisServiceImpl implements AiAnalysisService {

    private final ClaudeApiClient claudeApiClient;
    private final NaverNewsClient naverNewsClient;
    private final StockService stockService;
    private final UserRepository userRepository;
    private final SummaryPromptBuilder summaryPromptBuilder;
    private final StrategyPromptBuilder strategyPromptBuilder;
    private final RiskPromptBuilder riskPromptBuilder;

    @Override
    @Transactional
    public AiAnalysisResponse analyze(Long userId, AiAnalysisRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        if (!user.canAnalyze()) {
            throw new BusinessException(ErrorCode.AI_ANALYSIS_LIMIT_EXCEEDED);
        }

        StockInfoResponse stockInfo = stockService.getStockInfo(request.getStockCode());
        PromptContext context = buildContext(request, stockInfo, user);
        PromptBuilder builder = resolveBuilder(request.getAnalysisType());
        String prompt = builder.build(context);

        String result = claudeApiClient.analyze(prompt);

        user.incrementAnalysisCount();
        int remaining = 3 - user.getAiAnalysisCount();

        log.info("AI 분석 완료 - userId: {}, type: {}, 남은 횟수: {}",
                userId, request.getAnalysisType(), remaining);

        return AiAnalysisResponse.of(request.getAnalysisType(), result, remaining);
    }

    private PromptContext buildContext(AiAnalysisRequest request, StockInfoResponse stockInfo, User user) {
        PromptContext.PromptContextBuilder builder = PromptContext.builder()
                .stockInfo(stockInfo)
                .riskType(user.getRiskType());

        if (request.getAnalysisType() == AnalysisType.SUMMARY) {
            List<NewsResponse> articles = naverNewsClient.fetchNews(stockInfo.getStockName());
            builder.newsArticles(articles);
        }

        if (request.getAnalysisType() == AnalysisType.STRATEGY) {
            StockIndicatorResponse indicators = stockService.getIndicators(request.getStockCode());
            builder.indicators(indicators);
        }

        if (request.getAnalysisType() == AnalysisType.RISK) {
            if (request.getInvestmentAmount() == null) {
                throw new BusinessException(ErrorCode.INVALID_INPUT);
            }
            builder.investmentAmount(request.getInvestmentAmount());
        }

        return builder.build();
    }

    private PromptBuilder resolveBuilder(AnalysisType type) {
        return switch (type) {
            case SUMMARY -> summaryPromptBuilder;
            case STRATEGY -> strategyPromptBuilder;
            case RISK -> riskPromptBuilder;
        };
    }
}