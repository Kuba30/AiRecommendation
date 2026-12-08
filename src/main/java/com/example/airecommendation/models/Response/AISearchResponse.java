package com.example.airecommendation.models.Response;

import com.example.airecommendation.models.dto.ProductDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AISearchResponse implements Serializable {

    private List<ProductRecommendation> recommendations;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductRecommendation implements Serializable {
        private ProductDto product;
        private String explanation;
    }
}