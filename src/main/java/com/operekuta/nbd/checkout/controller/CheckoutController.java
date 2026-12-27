package com.operekuta.nbd.checkout.controller;

import com.operekuta.nbd.checkout.service.CheckoutService;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.net.URI;

@Controller
@RequestMapping("/checkout")
@Tag(name = "Checkout")
@SecurityRequirement(name = "sessionCookie")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping
    @Operation(summary = "Place an order from the current cart")
    @ApiResponse(responseCode = "303", description = "Redirects to the confirmation page")
    @ApiResponse(responseCode = "400", description = "Cart is empty or invalid")
    @ApiResponse(responseCode = "401", description = "Active authenticated session required")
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
    @Operation(summary = "Open the checkout confirmation page")
    public String confirmation() {
        return "checkout-confirmation";
    }
}
