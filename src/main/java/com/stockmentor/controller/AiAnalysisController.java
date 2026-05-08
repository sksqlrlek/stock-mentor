package com.stockmentor.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stockmentor.dto.AiAnalysisRequest;
import com.stockmentor.dto.AiAnalysisResponse;
import com.stockmentor.entity.User;
import com.stockmentor.service.AiAnalysisService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
public class AiAnalysisController {

    private final AiAnalysisService aiAnalysisService;

    @PostMapping
    public ResponseEntity<AiAnalysisResponse> analyze(
            @AuthenticationPrincipal User user,
            @RequestBody @Valid AiAnalysisRequest request) {
        return ResponseEntity.ok(aiAnalysisService.analyze(user.getId(), request));
    }
}