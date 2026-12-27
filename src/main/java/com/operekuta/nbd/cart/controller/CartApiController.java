package com.operekuta.nbd.cart.controller;

import com.operekuta.nbd.cart.dto.AddCartItemRequest;
import com.operekuta.nbd.cart.dto.CartView;
import com.operekuta.nbd.cart.dto.UpdateCartItemRequest;
import com.operekuta.nbd.cart.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cart")
@Tag(name = "Cart")
@SecurityRequirement(name = "sessionCookie")
public class CartApiController {

    private final CartService cartService;

    public CartApiController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "View the current cart")
    @ApiResponse(responseCode = "401", description = "Active authenticated session required")
    public CartView getCart(HttpServletRequest request, Authentication authentication) {
        return cartService.getCart(request, authentication);
    }

    @PostMapping(value = "/items/{productId}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Add a product to the cart")
    @ApiResponse(responseCode = "400", description = "Quantity is invalid")
    @ApiResponse(responseCode = "404", description = "Product not found")
    public CartView add(
            @PathVariable Long productId,
            @Valid @RequestBody AddCartItemRequest item,
            HttpServletRequest request,
            Authentication authentication
    ) {
        return cartService.add(request, authentication, productId, item.quantity());
    }

    @PutMapping(value = "/items/{productId}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Set a cart item quantity")
    @ApiResponse(responseCode = "400", description = "Quantity is invalid")
    @ApiResponse(responseCode = "404", description = "Product is not in the cart")
    public CartView update(
            @PathVariable Long productId,
            @Valid @RequestBody UpdateCartItemRequest item,
            HttpServletRequest request,
            Authentication authentication
    ) {
        return cartService.update(request, authentication, productId, item.quantity());
    }

    @DeleteMapping(value = "/items/{productId}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Remove a product from the cart")
    public CartView remove(
            @PathVariable Long productId,
            HttpServletRequest request,
            Authentication authentication
    ) {
        return cartService.remove(request, authentication, productId);
    }

    @DeleteMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Clear the current cart")
    @ApiResponse(responseCode = "204", description = "Cart cleared")
    public ResponseEntity<Void> clear(HttpServletRequest request, Authentication authentication) {
        cartService.clear(request, authentication);
        return ResponseEntity.noContent().build();
    }
}
