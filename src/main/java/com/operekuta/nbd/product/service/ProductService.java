package com.operekuta.nbd.product.service;

import com.operekuta.nbd.entity.Product;
import com.operekuta.nbd.entity.ProductImage;
import com.operekuta.nbd.product.dto.ProductView;
import com.operekuta.nbd.product.exception.ProductNotFoundException;
import com.operekuta.nbd.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Comparator;

@Service
public class ProductService {

    public static final int DEFAULT_PAGE_SIZE = 12;
    public static final List<Integer> PAGE_SIZES = List.of(6, 12, 24, 48);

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
    public Page<ProductView> findPage(String category, int page, int size) {
        int normalizedPage = Math.max(page, 0);
        int normalizedSize = PAGE_SIZES.contains(size) ? size : DEFAULT_PAGE_SIZE;
        PageRequest pageRequest = PageRequest.of(
                normalizedPage,
                normalizedSize,
                Sort.by(Sort.Direction.ASC, "name")
        );

        if (category == null) {
            return productRepository.findAllByOrderByNameAsc(pageRequest).map(this::toView);
        }
        return productRepository.findAllByCategoryIgnoreCaseOrderByNameAsc(category, pageRequest)
                .map(this::toView);
    }

    @Transactional(readOnly = true)
    public boolean categoryExists(String category) {
        return productRepository.existsByCategoryIgnoreCase(category);
    }

    @Transactional(readOnly = true)
    public List<String> findCategories() {
        return productRepository.findCategories();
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
