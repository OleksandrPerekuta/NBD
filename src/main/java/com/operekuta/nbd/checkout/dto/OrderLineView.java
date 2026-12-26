package com.operekuta.nbd.checkout.dto;

import java.math.BigDecimal;

public record OrderLineView(
        Long productId,
        String productName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
}
