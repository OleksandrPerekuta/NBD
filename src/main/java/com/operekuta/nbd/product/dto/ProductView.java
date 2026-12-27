package com.operekuta.nbd.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "A product shown in the catalogue")
public record ProductView(
        Long id,
        String name,
        String category,
        String description,
        BigDecimal price,
        List<String> imageUrls
) {
}
