package com.operekuta.nbd.config;

import com.operekuta.nbd.entity.Product;
import com.operekuta.nbd.entity.ProductImage;
import com.operekuta.nbd.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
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
    private static final String CLASSPATH_DATA_ROOT = "demo-data";

    private final ProductRepository productRepository;
    private final boolean enabled;
    private final String externalDataPath;

    public DemoDataInitializer(
            ProductRepository productRepository,
            @Value("${nbd.demo-data.enabled:true}") boolean enabled,
            @Value("${nbd.demo-data.path:}") String externalDataPath
    ) {
        this.productRepository = productRepository;
        this.enabled = enabled;
        this.externalDataPath = externalDataPath;
    }

    @Override
    @Transactional
    public void run(String... args) throws IOException {
        if (!enabled) {
            return;
        }

        Resource productsResource = productsResource();
        if (!productsResource.exists()) {
            log.warn("Demo data not found; skipping product import");
            return;
        }

        String productsJson;
        try (var inputStream = productsResource.getInputStream()) {
            productsJson = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }
        Map<?, ?> root = (Map<?, ?>) new SimpleJsonParser().parse(productsJson);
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
                String imagePath = resolveImagePath((String) imageValue);
                product.addImage(new ProductImage(
                        displayOrder++,
                        contentType(imagePath),
                        readImage(imagePath)
                ));
                imageCount++;
            }
            productRepository.save(product);
        }

        log.info("Imported {} demo products and {} product images", products.size(), imageCount);
    }

    private Resource productsResource() {
        if (externalDataPath == null || externalDataPath.isBlank()) {
            return new ClassPathResource(CLASSPATH_DATA_ROOT + "/products.json");
        }
        return new FileSystemResource(Path.of(externalDataPath).resolve("products.json"));
    }

    private byte[] readImage(String imagePath) throws IOException {
        if (externalDataPath == null || externalDataPath.isBlank()) {
            Resource resource = new ClassPathResource(CLASSPATH_DATA_ROOT + "/images/" + imagePath);
            if (!resource.exists()) {
                throw new IOException("Missing demo product image: " + imagePath);
            }
            try (var inputStream = resource.getInputStream()) {
                return inputStream.readAllBytes();
            }
        }

        Path imagesRoot = Path.of(externalDataPath).resolve("images").normalize();
        Path resolved = imagesRoot.resolve(imagePath).normalize();
        if (!resolved.startsWith(imagesRoot) || !Files.isRegularFile(resolved)) {
            throw new IOException("Missing demo product image: " + resolved);
        }
        return Files.readAllBytes(resolved);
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

    private String resolveImagePath(String imageUrl) {
        String imagePath = URI.create(imageUrl).getPath();
        int markerIndex = imagePath.indexOf(PRODUCT_IMAGES_MARKER);
        if (markerIndex < 0) {
            throw new IllegalArgumentException("Unsupported product image URL: " + imageUrl);
        }

        Path relativePath = Path.of(imagePath.substring(markerIndex + PRODUCT_IMAGES_MARKER.length()))
                .normalize();
        if (relativePath.isAbsolute() || relativePath.startsWith("..")) {
            throw new IllegalArgumentException("Product image path escapes the demo data directory");
        }
        return relativePath.toString().replace('\\', '/');
    }

    private String contentType(String imagePath) {
        String contentType = URLConnection.guessContentTypeFromName(imagePath);
        return contentType == null ? "image/webp" : contentType;
    }
}
