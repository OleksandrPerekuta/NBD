package com.operekuta.nbd.product.service;

import com.operekuta.nbd.entity.Product;
import com.operekuta.nbd.product.dto.ProductView;
import com.operekuta.nbd.product.exception.ProductNotFoundException;
import com.operekuta.nbd.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductView> findAll() {
        return productRepository.findAllByOrderByNameAsc().stream()
                .map(this::toView)
                .toList();
    }

    public ProductView findById(Long productId) {
        return productRepository.findById(productId)
                .map(this::toView)
                .orElseThrow(() -> new ProductNotFoundException(productId));
    }

    private ProductView toView(Product product) {
        return new ProductView(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice()
        );
    }
}
