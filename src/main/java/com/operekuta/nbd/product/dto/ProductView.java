package com.operekuta.nbd.product.dto;

import java.math.BigDecimal;

public record ProductView(
        Long id,
        String name,
        String description,
        BigDecimal price
) {
}
