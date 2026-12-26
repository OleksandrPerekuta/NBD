package com.operekuta.nbd.cart.controller;

import com.operekuta.nbd.cart.dto.AddCartItemRequest;
import com.operekuta.nbd.cart.dto.CartView;
import com.operekuta.nbd.cart.dto.UpdateCartItemRequest;
import com.operekuta.nbd.cart.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public CartView getCart(HttpServletRequest request, Authentication authentication) {
        return cartService.getCart(request, authentication);
    }

    @GetMapping(produces = MediaType.TEXT_HTML_VALUE)
    public String page(HttpServletRequest request, Authentication authentication, Model model) {
        model.addAttribute("cart", cartService.getCart(request, authentication));
        return "cart";
    }

    @PostMapping(value = "/items/{productId}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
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
    @ResponseBody
    public CartView update(
            @PathVariable Long productId,
            @Valid @RequestBody UpdateCartItemRequest item,
            HttpServletRequest request,
            Authentication authentication
    ) {
        return cartService.update(request, authentication, productId, item.quantity());
    }

    @DeleteMapping(value = "/items/{productId}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public CartView remove(
            @PathVariable Long productId,
            HttpServletRequest request,
            Authentication authentication
    ) {
        return cartService.remove(request, authentication, productId);
    }

    @DeleteMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Void> clear(HttpServletRequest request, Authentication authentication) {
        cartService.clear(request, authentication);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/items/{productId}", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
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
