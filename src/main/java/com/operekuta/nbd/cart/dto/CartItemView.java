package com.operekuta.nbd.cart.dto;

import java.math.BigDecimal;

public record CartItemView(
        Long productId,
        String name,
        String description,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal lineTotal
) {
}
