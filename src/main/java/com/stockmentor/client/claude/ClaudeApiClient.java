package com.stockmentor.client.claude;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.stockmentor.client.claude.dto.ClaudeRequest;
import com.stockmentor.client.claude.dto.ClaudeResponse;
import com.stockmentor.exception.BusinessException;
import com.stockmentor.exception.ErrorCode;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class ClaudeApiClient {

    private final WebClient webClient;
    private final String model;

    public ClaudeApiClient(
            @Value("${claude.api-key}") String apiKey,
            @Value("${claude.base-url}") String baseUrl,
            @Value("${claude.model}") String model) {
        this.model = model;
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("x-api-key", apiKey)
                .defaultHeader("anthropic-version", "2023-06-01")
                .build();
    }

    public String analyze(String prompt) {
        log.info("Claude API 분석 요청 - 프롬프트 길이: {}자", prompt.length());

        ClaudeResponse response = webClient.post()
                .uri("/v1/messages")
                .bodyValue(new ClaudeRequest(model, prompt))
                .retrieve()
                .onStatus(status -> status.isError(), res ->
                        res.bodyToMono(String.class)
                                .doOnNext(body -> log.error("Claude API 오류: {}", body))
                                .map(body -> new BusinessException(ErrorCode.CLAUDE_API_ERROR))
                )
                .bodyToMono(ClaudeResponse.class)
                .block();

        if (response == null) {
            throw new BusinessException(ErrorCode.CLAUDE_API_ERROR);
        }

        return response.getTextContent();
    }
}