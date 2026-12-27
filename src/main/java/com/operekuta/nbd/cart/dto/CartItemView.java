package com.operekuta.nbd.cart.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "One item in a shopping cart")
public record CartItemView(
        Long productId,
        String name,
        String description,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal lineTotal
) {
}
