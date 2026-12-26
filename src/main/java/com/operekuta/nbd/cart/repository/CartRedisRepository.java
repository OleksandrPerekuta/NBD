package com.operekuta.nbd.cart.repository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

@Repository
public class CartRedisRepository {

    private static final String CART_KEY_PREFIX = "cart:session:";

    private final StringRedisTemplate redisTemplate;
    private final Duration cartTtl;

    public CartRedisRepository(
            StringRedisTemplate redisTemplate,
            @Value("${spring.session.timeout:5m}") Duration cartTtl
    ) {
        this.redisTemplate = redisTemplate;
        this.cartTtl = cartTtl;
    }

    public void addQuantity(String sessionId, Long productId, Integer quantity) {
        redisTemplate.opsForHash().increment(key(sessionId), field(productId), quantity);
        refreshTtl(sessionId);
    }

    public void setQuantity(String sessionId, Long productId, Integer quantity) {
        redisTemplate.opsForHash().put(key(sessionId), field(productId), quantity.toString());
        refreshTtl(sessionId);
    }

    public boolean contains(String sessionId, Long productId) {
        return Boolean.TRUE.equals(redisTemplate.opsForHash().hasKey(key(sessionId), field(productId)));
    }

    public void remove(String sessionId, Long productId) {
        redisTemplate.opsForHash().delete(key(sessionId), field(productId));
        Long remainingItems = redisTemplate.opsForHash().size(key(sessionId));
        if (remainingItems == null || remainingItems == 0) {
            redisTemplate.delete(key(sessionId));
        } else {
            refreshTtl(sessionId);
        }
    }

    public Map<Long, Integer> findQuantities(String sessionId) {
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(key(sessionId));
        if (entries.isEmpty()) {
            return Map.of();
        }

        Map<Long, Integer> quantities = new LinkedHashMap<>();
        entries.forEach((productId, quantity) -> quantities.put(
                Long.valueOf(productId.toString()),
                Integer.valueOf(quantity.toString())
        ));
        refreshTtl(sessionId);
        return quantities;
    }

    public void clear(String sessionId) {
        redisTemplate.delete(key(sessionId));
    }

    public void refreshTtl(String sessionId) {
        redisTemplate.expire(key(sessionId), cartTtl);
    }

    public void refreshTtlIfPresent(String sessionId) {
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key(sessionId)))) {
            refreshTtl(sessionId);
        }
    }

    private String key(String sessionId) {
        return CART_KEY_PREFIX + sessionId;
    }

    private String field(Long productId) {
        return productId.toString();
    }
}
