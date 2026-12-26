package com.operekuta.nbd.product.service;

import com.operekuta.nbd.entity.ProductImage;
import com.operekuta.nbd.repository.ProductImageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductImageService {

    private final ProductImageRepository productImageRepository;

    public ProductImageService(ProductImageRepository productImageRepository) {
        this.productImageRepository = productImageRepository;
    }

    @Transactional(readOnly = true)
    public ImageContent findById(Long imageId) {
        ProductImage image = productImageRepository.findById(imageId)
                .orElseThrow(() -> new ProductImageNotFoundException(imageId));
        return new ImageContent(image.getContentType(), image.getImageData());
    }

    public record ImageContent(String contentType, byte[] data) {
    }

    public static class ProductImageNotFoundException extends RuntimeException {

        public ProductImageNotFoundException(Long imageId) {
            super("Product image not found: " + imageId);
        }
    }
}
