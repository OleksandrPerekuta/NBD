package com.operekuta.nbd.cart.controller;

import com.operekuta.nbd.cart.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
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
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping(produces = "text/html")
    public String page(HttpServletRequest request, Authentication authentication, Model model) {
        model.addAttribute("cart", cartService.getCart(request, authentication));
        return "cart";
    }

    @PostMapping("/items/{productId}")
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
    public String removeFromPage(
            @PathVariable Long productId,
            HttpServletRequest request,
            Authentication authentication
    ) {
        cartService.remove(request, authentication, productId);
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clearFromPage(HttpServletRequest request, Authentication authentication) {
        cartService.clear(request, authentication);
        return "redirect:/cart";
    }
}
