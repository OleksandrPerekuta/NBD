package com.operekuta.nbd.product.controller;

import com.operekuta.nbd.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@Tag(name = "Products")
public class ProductPageController {

    private final ProductService productService;

    public ProductPageController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping(value = "/products", produces = MediaType.TEXT_HTML_VALUE)
    @Operation(summary = "Open the product catalogue page")
    public String page() {
        return "redirect:/";
    }

    @GetMapping(value = "/products/{productId}", produces = MediaType.TEXT_HTML_VALUE)
    @Operation(summary = "Open a product page")
    public String detail(
            @PathVariable Long productId,
            @RequestParam(required = false) String from,
            Model model
    ) {
        model.addAttribute("product", productService.findById(productId));
        String backUrl = safeBackUrl(from);
        model.addAttribute("backUrl", backUrl);
        model.addAttribute("backLabel", "/".equals(backUrl) ? "Back to products" : "Back to catalogue");
        return "product-detail";
    }

    private String safeBackUrl(String from) {
        if (from == null || from.isBlank() || !from.startsWith("/") || from.startsWith("//")
                || from.contains("\r") || from.contains("\n")) {
            return "/";
        }
        return from;
    }
}
