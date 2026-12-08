package com.example.airecommendation.service.Impl;

import com.example.airecommendation.models.Response.IamResponse;
import com.example.airecommendation.models.dto.ProductDto;
import com.example.airecommendation.models.entities.ProductEntity;
import com.example.airecommendation.models.Response.AISearchResponse;
import com.example.airecommendation.models.dto.request.AISearchRequest;
import com.example.airecommendation.repository.ProductRepository;
import com.example.airecommendation.service.AIService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AIServiceImpl implements AIService {

    private final ProductRepository productRepository;
    private final AnthropicChatModel chatModel;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public IamResponse<AISearchResponse> search(AISearchRequest request) {
        log.debug("AI search query={}", request.getQuery());

        List<ProductDto> products = fetchProducts();
        if (products.isEmpty()) {
            throw new RuntimeException("No products available");
        }

        String userMessage = buildUserMessage(request);
        log.debug("User message: {}", userMessage);

        String aiResponse = chatModel.call(new Prompt(List.of(
                new SystemMessage(buildSystemPrompt(products)),
                new UserMessage(userMessage)
        ))).getResult().getOutput().getText();

        log.debug("AI response: {}", aiResponse);
        return IamResponse.success(parseResponse(aiResponse, products));
    }

    // ── helpers ──────────────────────────────────────────────

    private String buildUserMessage(AISearchRequest request) {
        StringBuilder sb = new StringBuilder();
        sb.append("Symptoms: ").append(request.getQuery());

        if (request.getQaPairs() != null && !request.getQaPairs().isEmpty()) {
            sb.append("\n\nAdditional info:");
            request.getQaPairs().forEach(a -> sb.append("\n- ").append(a));
        }

        return sb.toString();
    }

    private String buildSystemPrompt(List<ProductDto> products) {
        String catalog = products.stream()
                .map(p -> "ID:%d | %s | Price:%s | Category:%s\nDesc: %s"
                        .formatted(p.getId(), p.getName(),
                                p.getPrice(), p.getCategoryName(),
                                p.getDescription()))
                .collect(Collectors.joining("\n---\n"));

        return """
                You are a pharmacy assistant. Based on the customer's symptoms
                and answers, find the most suitable products from the catalog.
                
                PRODUCT CATALOG:
                %s
                
                Respond ONLY with valid JSON:
                {
                  "recommendations": [
                    {
                      "productId": 1,
                      "explanation": "Brief explanation why this product fits"
                    }
                  ]
                }
                
                Rules:
                - Recommend 1-3 products maximum
                - Explanation max 2 sentences
                - Only recommend products from the catalog
                - Return ONLY JSON, no markdown, no extra text
                """.formatted(catalog);
    }

    private AISearchResponse parseResponse(String json, List<ProductDto> products) {
        try {
            String clean = json
                    .replaceAll("```json", "")
                    .replaceAll("```", "")
                    .trim();

            JsonNode root = objectMapper.readTree(clean);

            List<AISearchResponse.ProductRecommendation> recommendations = new ArrayList<>();
            root.path("recommendations").forEach(rec -> {
                long productId = rec.path("productId").asLong();
                String explanation = rec.path("explanation").asText();
                products.stream()
                        .filter(p -> p.getId().equals(productId))
                        .findFirst()
                        .ifPresent(p -> recommendations.add(
                                AISearchResponse.ProductRecommendation.builder()
                                        .product(p)
                                        .explanation(explanation)
                                        .build()));
            });

            return AISearchResponse.builder()
                    .recommendations(recommendations)
                    .build();

        } catch (Exception e) {
            log.error("Failed to parse AI response: {}", e.getMessage());
            throw new RuntimeException("Failed to parse AI response");
        }
    }

    private List<ProductDto> fetchProducts() {
        return productRepository.findAllInStock()
                .stream()
                .map(this::toDto)
                .toList();
    }

    private ProductDto toDto(ProductEntity entity) {
        ProductDto dto = new ProductDto();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setPrice(entity.getPrice());
        dto.setDescription(entity.getDescription());
        dto.setStock(entity.getStock());
        if (entity.getCategory() != null) {
            dto.setCategoryId(entity.getCategory().getId());
            dto.setCategoryName(entity.getCategory().getName());
        }
        return dto;
    }
}


