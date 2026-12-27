package com.operekuta.nbd.product.controller;

import com.operekuta.nbd.product.dto.ProductView;
import com.operekuta.nbd.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/products")
@Tag(name = "Products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "List products", description = "Returns all products ordered by name.")
    public List<ProductView> findAll() {
        return productService.findAll();
    }

    @GetMapping(value = "/{productId}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get a product")
    @ApiResponse(responseCode = "404", description = "Product not found")
    public ProductView findById(@PathVariable Long productId) {
        return productService.findById(productId);
    }
}
