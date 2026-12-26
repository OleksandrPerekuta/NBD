package com.operekuta.nbd.checkout.controller;

import com.operekuta.nbd.checkout.service.CheckoutService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/checkout")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping
    public ResponseEntity<Void> checkout(
            HttpServletRequest request,
            Authentication authentication
    ) {
        checkoutService.checkout(request, authentication);
        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create("/checkout/confirmation"));
        return new ResponseEntity<>(headers, HttpStatus.SEE_OTHER);
    }

    @GetMapping("/confirmation")
    public String confirmation() {
        return "Checkout completed";
    }
}
