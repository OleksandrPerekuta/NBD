package com.operekuta.nbd.cart.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartRedisRepositoryTest {

    private static final String SESSION_ID = "session-123";
    private static final String CART_KEY = "cart:session:" + SESSION_ID;
    private static final Duration CART_TTL = Duration.ofMinutes(5);

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private HashOperations<String, Object, Object> hashOperations;

    private CartRedisRepository repository;

    @BeforeEach
    void setUp() {
        lenient().when(redisTemplate.opsForHash()).thenReturn(hashOperations);
        repository = new CartRedisRepository(redisTemplate, CART_TTL);
    }

    @Test
    void addQuantityUsesProductIdAsHashFieldAndRefreshesTtl() {
        repository.addQuantity(SESSION_ID, 42L, 3);

        verify(hashOperations).increment(CART_KEY, "42", 3);
        verify(redisTemplate).expire(CART_KEY, CART_TTL);
    }

    @Test
    void setQuantityStoresQuantityAsStringAndRefreshesTtl() {
        repository.setQuantity(SESSION_ID, 42L, 4);

        verify(hashOperations).put(CART_KEY, "42", "4");
        verify(redisTemplate).expire(CART_KEY, CART_TTL);
    }

    @Test
    void findQuantitiesConvertsRedisHashValuesToTypedMap() {
        when(hashOperations.entries(CART_KEY)).thenReturn(Map.of("42", "3", "7", "1"));

        Map<Long, Integer> quantities = repository.findQuantities(SESSION_ID);

        assertEquals(Map.of(42L, 3, 7L, 1), quantities);
        verify(redisTemplate).expire(CART_KEY, CART_TTL);
    }

    @Test
    void findQuantitiesReturnsEmptyMapWithoutRefreshingMissingCart() {
        when(hashOperations.entries(CART_KEY)).thenReturn(Map.of());

        Map<Long, Integer> quantities = repository.findQuantities(SESSION_ID);

        assertTrue(quantities.isEmpty());
        verify(redisTemplate).opsForHash();
        verify(redisTemplate, never()).expire(CART_KEY, CART_TTL);
    }

    @Test
    void removeDeletesEmptyCartAndKeepsTtlForNonEmptyCart() {
        when(hashOperations.size(CART_KEY)).thenReturn(0L);

        repository.remove(SESSION_ID, 42L);

        verify(hashOperations).delete(CART_KEY, "42");
        verify(redisTemplate).delete(CART_KEY);

        when(hashOperations.size(CART_KEY)).thenReturn(1L);

        repository.remove(SESSION_ID, 7L);

        verify(hashOperations).delete(CART_KEY, "7");
        verify(redisTemplate).expire(CART_KEY, CART_TTL);
    }

    @Test
    void refreshTtlIfPresentDoesNothingForMissingCart() {
        when(redisTemplate.hasKey(CART_KEY)).thenReturn(false);

        repository.refreshTtlIfPresent(SESSION_ID);

        verify(redisTemplate).hasKey(CART_KEY);
    }
}
