package com.operekuta.nbd.config;

import com.operekuta.nbd.entity.Product;
import com.operekuta.nbd.entity.ProductImage;
import com.operekuta.nbd.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class DemoDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataInitializer.class);
    private static final String PRODUCT_IMAGES_MARKER = "/product-images/";

    private final ProductRepository productRepository;
    private final boolean enabled;
    private final Path dataPath;

    public DemoDataInitializer(
            ProductRepository productRepository,
            @Value("${nbd.demo-data.enabled:true}") boolean enabled,
            @Value("${nbd.demo-data.path:${user.home}/Downloads/demo-data}") Path dataPath
    ) {
        this.productRepository = productRepository;
        this.enabled = enabled;
        this.dataPath = dataPath;
    }

    @Override
    @Transactional
    public void run(String... args) throws IOException {
        if (!enabled) {
            return;
        }

        Path productsFile = dataPath.resolve("products.json");
        Path imagesRoot = dataPath.resolve("images");
        if (!Files.isRegularFile(productsFile) || !Files.isDirectory(imagesRoot)) {
            log.warn("Demo data not found at {}; skipping product import", dataPath);
            return;
        }

        Map<?, ?> root = (Map<?, ?>) new SimpleJsonParser().parse(Files.readString(productsFile));
        List<?> products = (List<?>) root.get("products");

        if (productRepository.count() > 0) {
            synchronizeCategories(products);
            return;
        }

        int imageCount = 0;
        for (Object productValue : products) {
            Map<?, ?> productData = (Map<?, ?>) productValue;
            Product product = new Product(
                    (String) productData.get("title"),
                    (String) productData.get("category"),
                    (String) productData.get("description"),
                    (BigDecimal) productData.get("price")
            );

            int displayOrder = 0;
            for (Object imageValue : (List<?>) productData.get("images")) {
                Path imagePath = resolveImagePath(imagesRoot, (String) imageValue);
                if (!Files.isRegularFile(imagePath)) {
                    throw new IOException("Missing demo product image: " + imagePath);
                }
                product.addImage(new ProductImage(
                        displayOrder++,
                        contentType(imagePath),
                        Files.readAllBytes(imagePath)
                ));
                imageCount++;
            }
            productRepository.save(product);
        }

        log.info("Imported {} demo products and {} product images", products.size(), imageCount);
    }

    private void synchronizeCategories(List<?> products) {
        Map<String, Product> existingProducts = new HashMap<>();
        for (Product product : productRepository.findAll()) {
            existingProducts.put(product.getName(), product);
        }

        int updatedCount = 0;
        for (Object productValue : products) {
            Map<?, ?> productData = (Map<?, ?>) productValue;
            String productName = (String) productData.get("title");
            String category = (String) productData.get("category");
            Product existingProduct = existingProducts.get(productName);
            if (existingProduct != null && !Objects.equals(existingProduct.getCategory(), category)) {
                existingProduct.setCategory(category);
                updatedCount++;
            }
        }

        if (updatedCount > 0) {
            productRepository.saveAll(existingProducts.values());
        }
        log.info("Synchronized categories for {} existing demo products", updatedCount);
    }

    private Path resolveImagePath(Path imagesRoot, String imageUrl) {
        String imagePath = URI.create(imageUrl).getPath();
        int markerIndex = imagePath.indexOf(PRODUCT_IMAGES_MARKER);
        if (markerIndex < 0) {
            throw new IllegalArgumentException("Unsupported product image URL: " + imageUrl);
        }

        Path resolved = imagesRoot.resolve(imagePath.substring(markerIndex + PRODUCT_IMAGES_MARKER.length()))
                .normalize();
        if (!resolved.startsWith(imagesRoot.normalize())) {
            throw new IllegalArgumentException("Product image path escapes the demo data directory");
        }
        return resolved;
    }

    private String contentType(Path imagePath) throws IOException {
        String contentType = Files.probeContentType(imagePath);
        return contentType == null ? "image/webp" : contentType;
    }
}
