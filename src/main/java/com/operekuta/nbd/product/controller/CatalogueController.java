package com.operekuta.nbd.product.controller;

import com.operekuta.nbd.product.exception.CategoryNotFoundException;
import com.operekuta.nbd.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@Tag(name = "Products")
public class CatalogueController {

    private final ProductService productService;

    public CatalogueController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
    @Operation(summary = "Open the paginated product catalogue")
    public String allProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            Model model
    ) {
        return renderPage(null, page, size, model);
    }

    @GetMapping(value = "/{category}", produces = MediaType.TEXT_HTML_VALUE)
    @Operation(summary = "Open a category page")
    public String categoryProducts(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            Model model
    ) {
        if (!productService.categoryExists(category)) {
            throw new CategoryNotFoundException(category);
        }
        return renderPage(category, page, size, model);
    }

    private String renderPage(String category, int page, int size, Model model) {
        Page<?> productPage = productService.findPage(category, page, size);
        model.addAttribute("products", productPage.getContent());
        model.addAttribute("productPage", productPage);
        model.addAttribute("categories", productService.findCategories());
        model.addAttribute("pageSizes", ProductService.PAGE_SIZES);
        model.addAttribute("category", category);
        model.addAttribute("pagePath", category == null ? "/" : "/" + category);
        model.addAttribute("pageTitle", category == null
                ? "Product catalogue"
                : "Products in category: " + category);
        return "products";
    }
}
