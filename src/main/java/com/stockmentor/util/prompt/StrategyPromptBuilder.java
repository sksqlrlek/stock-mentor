package com.stockmentor.util.prompt;

import java.util.List;

import org.springframework.stereotype.Component;

import com.stockmentor.dto.StockIndicatorResponse;

@Component
public class StrategyPromptBuilder extends PromptBuilder {

    @Override
    protected String defineRole() {
        return "당신은 주식 투자 초보자를 위한 AI 투자 어시스턴트입니다. "
                + "복잡한 기술적 지표를 쉬운 말로 풀어서 설명하며, "
                + "투자 결정을 대신하지 않고 참고 정보를 제공합니다.";
    }

    @Override
    protected String formatData(PromptContext context) {
        StockIndicatorResponse ind = context.getIndicators();

        Double latestRsi = getLatest(ind.getRsi());
        Double latestMa20 = getLatest(ind.getMa20());
        Double latestMacd = getLatest(ind.getMacdLine());
        Double latestSignal = getLatest(ind.getSignalLine());

        return String.format("""
                [종목 정보]
                - 종목명: %s (%s)
                - 현재가: %s원
                - PER: %s / PBR: %s

                [기술적 지표]
                - RSI(14): %s
                - MA20: %s원
                - MACD: %s / Signal: %s
                """,
                context.getStockInfo().getStockName(),
                context.getStockInfo().getStockCode(),
                context.getStockInfo().getCurrentPrice(),
                context.getStockInfo().getPer(),
                context.getStockInfo().getPbr(),
                latestRsi != null ? String.format("%.2f", latestRsi) : "계산 불가",
                latestMa20 != null ? String.format("%.0f", latestMa20) : "계산 불가",
                latestMacd != null ? String.format("%.2f", latestMacd) : "계산 불가",
                latestSignal != null ? String.format("%.2f", latestSignal) : "계산 불가"
        );
    }

    @Override
    protected String defineInstruction(PromptContext context) {
        return """
                위 데이터를 바탕으로 다음 형식으로 분석해주세요:

                📈 단기 전략 (1~4주)
                현재 기술적 지표 상태를 초보자도 이해할 수 있게 설명하고, 단기 매매 타이밍을 안내해주세요.

                📊 중기 전략 (1~3개월)
                추세와 모멘텀을 기반으로 중기 투자 관점의 전략을 설명해주세요.

                🏦 장기 전략 (6개월 이상)
                기업 가치 지표(PER, PBR)를 활용해 장기 보유 관점의 판단 기준을 설명해주세요.

                ⚠️ 주의사항
                이 분석은 투자 참고용 정보이며 실제 투자 결정은 본인의 판단과 책임 하에 이루어져야 합니다.
                """;
    }

    private Double getLatest(List<Double> list) {
        if (list == null || list.isEmpty()) return null;
        return list.stream()
                .filter(v -> v != null)
                .reduce((a, b) -> b)
                .orElse(null);
    }
}