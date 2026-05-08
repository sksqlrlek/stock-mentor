package com.stockmentor.util.prompt;

import java.util.List;

import org.springframework.stereotype.Component;

import com.stockmentor.dto.NewsResponse;

@Component
public class SummaryPromptBuilder extends PromptBuilder {

    @Override
    protected String defineRole() {
        return "당신은 주식 투자 초보자를 위한 AI 투자 어시스턴트입니다. "
                + "복잡한 금융 정보를 누구나 이해할 수 있는 쉬운 언어로 설명합니다.";
    }

    @Override
    protected String formatData(PromptContext context) {
        StringBuilder sb = new StringBuilder();

        sb.append(String.format("""
                [종목 정보]
                - 종목명: %s (%s)
                - 현재가: %s원
                - 전일 대비: %s원 (%s%%)
                - 시가총액: %s억
                - PER: %s / PBR: %s
                - 52주 최고가: %s원 / 최저가: %s원
                """,
                context.getStockInfo().getStockName(),
                context.getStockInfo().getStockCode(),
                context.getStockInfo().getCurrentPrice(),
                context.getStockInfo().getPriceChange(),
                context.getStockInfo().getPriceChangeRate(),
                context.getStockInfo().getMarketCap(),
                context.getStockInfo().getPer(),
                context.getStockInfo().getPbr(),
                context.getStockInfo().getHigh52Week(),
                context.getStockInfo().getLow52Week()
        ));

        List<NewsResponse> articles = context.getNewsArticles();
        if (articles != null && !articles.isEmpty()) {
            sb.append("\n[최근 뉴스]\n");
            for (int i = 0; i < articles.size(); i++) {
                sb.append(String.format("%d. %s\n", i + 1, articles.get(i).getTitle()));
            }
        }

        return sb.toString();
    }

    @Override
    protected String defineInstruction(PromptContext context) {
        return """
                위 데이터를 바탕으로 다음 형식으로 종목을 분석해주세요:

                🏢 기업 소개
                이 기업이 어떤 사업을 하는지 주식 초보자도 이해할 수 있게 2~3문장으로 설명해주세요.

                📊 현재 주가 상황
                현재 주가 수준이 어떤지, 52주 최고/최저가 대비 어느 위치인지 쉽게 설명해주세요.

                📰 뉴스 분위기
                최근 뉴스들의 전반적인 분위기가 긍정적인지 부정적인지 한 줄로 요약해주세요.

                💡 종합 의견
                위 정보를 종합해서 이 종목에 대한 전반적인 평가를 초보자 눈높이에서 설명해주세요.

                ⚠️ 주의사항
                이 분석은 투자 참고용 정보이며 실제 투자 결정은 본인의 판단과 책임 하에 이루어져야 합니다.
                """;
    }
}