package com.operekuta.nbd.cart.controller;

import com.operekuta.nbd.cart.dto.AddCartItemRequest;
import com.operekuta.nbd.cart.dto.CartView;
import com.operekuta.nbd.cart.dto.UpdateCartItemRequest;
import com.operekuta.nbd.cart.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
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
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartView getCart(HttpServletRequest request, Authentication authentication) {
        return cartService.getCart(request, authentication);
    }

    @PostMapping("/items/{productId}")
    public CartView add(
            @PathVariable Long productId,
            @Valid @RequestBody AddCartItemRequest item,
            HttpServletRequest request,
            Authentication authentication
    ) {
        return cartService.add(request, authentication, productId, item.quantity());
    }

    @PutMapping("/items/{productId}")
    public CartView update(
            @PathVariable Long productId,
            @Valid @RequestBody UpdateCartItemRequest item,
            HttpServletRequest request,
            Authentication authentication
    ) {
        return cartService.update(request, authentication, productId, item.quantity());
    }

    @DeleteMapping("/items/{productId}")
    public CartView remove(
            @PathVariable Long productId,
            HttpServletRequest request,
            Authentication authentication
    ) {
        return cartService.remove(request, authentication, productId);
    }

    @DeleteMapping
    public ResponseEntity<Void> clear(HttpServletRequest request, Authentication authentication) {
        cartService.clear(request, authentication);
        return ResponseEntity.noContent().build();
    }
}
