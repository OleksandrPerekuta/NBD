package com.operekuta.nbd.cart.repository;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("redis-integration")
@EnabledIfEnvironmentVariable(named = "NBD_REDIS_INTEGRATION_TESTS", matches = "true")
class CartRedisRepositoryIntegrationTest {

    private static final String SESSION_ID = "integration-session";
    private static final String OTHER_SESSION_ID = "other-integration-session";

    private static LettuceConnectionFactory connectionFactory;
    private static StringRedisTemplate redisTemplate;
    private static CartRedisRepository repository;

    @BeforeAll
    static void connectToRedis() {
        String host = System.getenv().getOrDefault("NBD_REDIS_HOST", "localhost");
        int port = Integer.parseInt(System.getenv().getOrDefault("NBD_REDIS_PORT", "6379"));

        connectionFactory = new LettuceConnectionFactory(host, port);
        connectionFactory.afterPropertiesSet();
        redisTemplate = new StringRedisTemplate(connectionFactory);
        redisTemplate.afterPropertiesSet();
        repository = new CartRedisRepository(redisTemplate, Duration.ofMinutes(5));
    }

    @BeforeEach
    void clearTestCarts() {
        repository.clear(SESSION_ID);
        repository.clear(OTHER_SESSION_ID);
    }

    @AfterAll
    static void closeRedis() {
        if (connectionFactory != null) {
            connectionFactory.destroy();
        }
    }

    @Test
    void storesCartQuantitiesInRedisHashWithTtl() {
        repository.addQuantity(SESSION_ID, 42L, 2);
        repository.addQuantity(SESSION_ID, 42L, 1);
        repository.setQuantity(SESSION_ID, 7L, 4);

        assertEquals(Map.of(42L, 3, 7L, 4), repository.findQuantities(SESSION_ID));

        Long ttl = redisTemplate.getExpire("cart:session:" + SESSION_ID, TimeUnit.SECONDS);
        assertTrue(ttl > 0 && ttl <= Duration.ofMinutes(5).toSeconds());
    }

    @Test
    void keepsCartsIsolatedBySessionAndSupportsRemoval() {
        repository.addQuantity(SESSION_ID, 42L, 1);
        repository.addQuantity(OTHER_SESSION_ID, 42L, 5);

        assertEquals(Map.of(42L, 1), repository.findQuantities(SESSION_ID));
        assertEquals(Map.of(42L, 5), repository.findQuantities(OTHER_SESSION_ID));

        repository.remove(SESSION_ID, 42L);

        assertTrue(repository.findQuantities(SESSION_ID).isEmpty());
        assertEquals(Map.of(42L, 5), repository.findQuantities(OTHER_SESSION_ID));
    }
}
