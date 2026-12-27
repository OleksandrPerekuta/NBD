package com.operekuta.nbd.checkout.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Schema(description = "A completed order")
public record OrderView(
        Long id,
        Instant orderDate,
        BigDecimal totalAmount,
        List<OrderLineView> items
) {
}
