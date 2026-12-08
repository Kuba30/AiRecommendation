package com.example.airecommendation.models.dto;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class ProductDto implements Serializable {
    private Long id;
    private String name;
    private BigDecimal price;
    private String description;
    private Integer stock;
    private Integer categoryId;
    private String categoryName;
}
