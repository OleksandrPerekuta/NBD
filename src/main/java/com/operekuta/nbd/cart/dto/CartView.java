package com.operekuta.nbd.cart.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "The current session cart")
public record CartView(
        List<CartItemView> items,
        BigDecimal totalPrice
) {
}
