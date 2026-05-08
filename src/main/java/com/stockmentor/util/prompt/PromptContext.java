package com.stockmentor.util.prompt;

import java.util.List;

import com.stockmentor.dto.NewsResponse;
import com.stockmentor.dto.StockIndicatorResponse;
import com.stockmentor.dto.StockInfoResponse;
import com.stockmentor.entity.User;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PromptContext {
    private StockInfoResponse stockInfo;
    private StockIndicatorResponse indicators;
    private List<NewsResponse> newsArticles;
    private User.RiskType riskType;
    private Long investmentAmount;
}
