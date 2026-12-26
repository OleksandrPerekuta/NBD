package com.operekuta.nbd.checkout.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderView(
        Long id,
        Instant orderDate,
        BigDecimal totalAmount,
        List<OrderLineView> items
) {
}
