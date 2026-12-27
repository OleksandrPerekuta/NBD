package com.operekuta.nbd.cart.controller;

import com.operekuta.nbd.cart.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/cart")
@Tag(name = "Cart")
@SecurityRequirement(name = "sessionCookie")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping(produces = "text/html")
    @Operation(summary = "Open the cart page")
    public String page(HttpServletRequest request, Authentication authentication, Model model) {
        model.addAttribute("cart", cartService.getCart(request, authentication));
        return "cart";
    }

    @PostMapping("/items/{productId}")
    @Operation(summary = "Add a product from the cart page")
    public String addFromPage(
            @PathVariable Long productId,
            @RequestParam Integer quantity,
            HttpServletRequest request,
            Authentication authentication
    ) {
        cartService.add(request, authentication, productId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/items/{productId}/update")
    @Operation(summary = "Update a cart item from the cart page")
    public String updateFromPage(
            @PathVariable Long productId,
            @RequestParam Integer quantity,
            HttpServletRequest request,
            Authentication authentication
    ) {
        cartService.update(request, authentication, productId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/items/{productId}/remove")
    @Operation(summary = "Remove a cart item from the cart page")
    public String removeFromPage(
            @PathVariable Long productId,
            HttpServletRequest request,
            Authentication authentication
    ) {
        cartService.remove(request, authentication, productId);
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    @Operation(summary = "Clear the cart from the cart page")
    public String clearFromPage(HttpServletRequest request, Authentication authentication) {
        cartService.clear(request, authentication);
        return "redirect:/cart";
    }
}
