package com.operekuta.nbd.product.controller;

import com.operekuta.nbd.product.dto.ProductView;
import com.operekuta.nbd.product.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.http.MediaType;

import java.util.List;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<ProductView> findAll() {
        return productService.findAll();
    }

    @GetMapping(produces = MediaType.TEXT_HTML_VALUE)
    public String page(Model model) {
        return "redirect:/";
    }

    @GetMapping(value = "/{productId}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ProductView findById(@PathVariable Long productId) {
        return productService.findById(productId);
    }

    @GetMapping(value = "/{productId}", produces = MediaType.TEXT_HTML_VALUE)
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
