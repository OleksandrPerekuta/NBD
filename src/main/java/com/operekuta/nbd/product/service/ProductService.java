package com.operekuta.nbd.product.service;

import com.operekuta.nbd.entity.Product;
import com.operekuta.nbd.entity.ProductImage;
import com.operekuta.nbd.product.dto.ProductView;
import com.operekuta.nbd.product.exception.ProductNotFoundException;
import com.operekuta.nbd.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Comparator;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductView> findAll() {
        return productRepository.findAllByOrderByNameAsc().stream()
                .map(this::toView)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductView findById(Long productId) {
        return productRepository.findById(productId)
                .map(this::toView)
                .orElseThrow(() -> new ProductNotFoundException(productId));
    }

    private ProductView toView(Product product) {
        return new ProductView(
                product.getId(),
                product.getName(),
                product.getCategory(),
                product.getDescription(),
                product.getPrice(),
                product.getImages().stream()
                        .sorted(Comparator.comparing(ProductImage::getDisplayOrder))
                        .map(image -> "/products/images/" + image.getId())
                        .toList()
        );
    }
}
