package com.operekuta.nbd.cart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AddCartItemRequest(
        @NotNull
        @Min(1)
        Integer quantity
) {
}
