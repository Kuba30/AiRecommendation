package com.example.airecommendation.controller;

import com.example.airecommendation.models.dto.request.AISearchRequest;
import com.example.airecommendation.models.Response.AISearchResponse;
import com.example.airecommendation.models.Response.IamResponse;
import com.example.airecommendation.service.AIService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AIController {

    private final AIService aiService;

    @PostMapping("/search")
    public ResponseEntity<IamResponse<AISearchResponse>> search(
            @Valid @RequestBody AISearchRequest request) {
        log.trace("POST /api/ai/search query={}", request.getQuery());
        return ResponseEntity.ok(aiService.search(request));
    }
}