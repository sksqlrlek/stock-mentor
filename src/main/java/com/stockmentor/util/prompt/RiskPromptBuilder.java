package com.stockmentor.util.prompt;

import org.springframework.stereotype.Component;

import com.stockmentor.entity.User;

@Component
public class RiskPromptBuilder extends PromptBuilder {

    @Override
    protected String defineRole() {
        return "당신은 주식 투자 초보자를 위한 리스크 관리 전문 AI 어시스턴트입니다. "
                + "투자자의 성향에 맞는 안전한 자산 배분과 리스크 관리 방법을 안내합니다.";
    }

    @Override
    protected String formatData(PromptContext context) {
        User.RiskType riskType = context.getRiskType();

        String riskTypeKor = switch (riskType) {
            case AGGRESSIVE -> "공격형 (높은 수익을 추구하며 리스크를 감수함)";
            case NEUTRAL -> "중립형 (적절한 수익과 안정성을 동시에 추구함)";
            case CONSERVATIVE -> "안정형 (원금 보전을 최우선으로 함)";
        };

        return String.format("""
                [투자자 정보]
                - 투자 성향: %s
                - 투자 예정 금액: %s원

                [종목 정보]
                - 종목명: %s (%s)
                - 현재가: %s원
                - 52주 최고가: %s원 / 최저가: %s원
                - PER: %s / PBR: %s
                """,
                riskTypeKor,
                String.format("%,d", context.getInvestmentAmount()),
                context.getStockInfo().getStockName(),
                context.getStockInfo().getStockCode(),
                context.getStockInfo().getCurrentPrice(),
                context.getStockInfo().getHigh52Week(),
                context.getStockInfo().getLow52Week(),
                context.getStockInfo().getPer(),
                context.getStockInfo().getPbr()
        );
    }

    @Override
    protected String defineInstruction(PromptContext context) {
        return """
                위 정보를 바탕으로 다음 형식으로 리스크 관리 가이드를 제공해주세요:

                💰 포지션 크기 제안
                투자 예정 금액 기준으로 이 종목에 적절한 투자 비중과 금액을 제안해주세요.

                🛡️ 손절 기준 설정
                투자 성향에 맞는 손절 기준선(%)과 구체적인 손절 가격대를 안내해주세요.

                🎯 목표 수익률 설정
                투자 성향에 맞는 현실적인 목표 수익률과 분할 매도 전략을 안내해주세요.

                📋 분산 투자 가이드
                이 종목 외에 포트폴리오 전체 구성에 대한 기본적인 분산 투자 조언을 해주세요.

                ⚠️ 주의사항
                이 가이드는 투자 참고용 정보이며 실제 투자 결정은 본인의 판단과 책임 하에 이루어져야 합니다.
                """;
    }
}