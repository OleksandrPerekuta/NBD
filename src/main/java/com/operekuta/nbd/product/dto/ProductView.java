package com.operekuta.nbd.product.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductView(
        Long id,
        String name,
        String category,
        String description,
        BigDecimal price,
        List<String> imageUrls
) {
}
