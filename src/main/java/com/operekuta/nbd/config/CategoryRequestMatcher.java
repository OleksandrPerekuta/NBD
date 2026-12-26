package com.operekuta.nbd.config;

import com.operekuta.nbd.repository.ProductRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.web.util.matcher.RequestMatcher;

import java.util.Set;

public class CategoryRequestMatcher implements RequestMatcher {

    private static final Set<String> RESERVED_PATHS = Set.of(
            "/cart",
            "/orders",
            "/login",
            "/register",
            "/products",
            "/session",
            "/h2-console",
            "/error"
    );

    private final ProductRepository productRepository;

    public CategoryRequestMatcher(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public boolean matches(HttpServletRequest request) {
        if (!"GET".equalsIgnoreCase(request.getMethod())) {
            return false;
        }

        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (path.length() < 2 || path.indexOf('/', 1) >= 0 || RESERVED_PATHS.contains(path)) {
            return false;
        }

        return productRepository.existsByCategoryIgnoreCase(path.substring(1));
    }
}
