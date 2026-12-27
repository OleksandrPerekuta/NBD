package com.operekuta.nbd.cart.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Quantity to add to the cart")
public record AddCartItemRequest(
        @NotNull
        @Min(1)
        Integer quantity
) {
}
