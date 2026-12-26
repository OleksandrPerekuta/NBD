package com.operekuta.nbd.checkout.service;

import com.operekuta.nbd.cart.repository.CartRedisRepository;
import com.operekuta.nbd.cart.service.CartService;
import com.operekuta.nbd.checkout.dto.OrderLineView;
import com.operekuta.nbd.checkout.dto.OrderView;
import com.operekuta.nbd.checkout.exception.EmptyCartException;
import com.operekuta.nbd.entity.Order;
import com.operekuta.nbd.entity.OrderItem;
import com.operekuta.nbd.entity.Product;
import com.operekuta.nbd.entity.User;
import com.operekuta.nbd.product.exception.ProductNotFoundException;
import com.operekuta.nbd.repository.OrderRepository;
import com.operekuta.nbd.repository.ProductRepository;
import com.operekuta.nbd.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class CheckoutService {

    private static final int CART_CLEANUP_ATTEMPTS = 3;
    private static final Logger log = LoggerFactory.getLogger(CheckoutService.class);

    private final CartService cartService;
    private final CartRedisRepository cartRedisRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public CheckoutService(
            CartService cartService,
            CartRedisRepository cartRedisRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            OrderRepository orderRepository
    ) {
        this.cartService = cartService;
        this.cartRedisRepository = cartRedisRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public OrderView checkout(HttpServletRequest request, Authentication authentication) {
        String sessionId = cartService.requireActiveSessionId(request, authentication);
        Map<Long, Integer> quantities = cartRedisRepository.findQuantities(sessionId);
        if (quantities.isEmpty()) {
            throw new EmptyCartException();
        }

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user no longer exists"));

        Order order = new Order(user, Instant.now(), BigDecimal.ZERO);
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> entry : quantities.entrySet()) {
            Integer quantity = entry.getValue();
            if (quantity == null || quantity < 1) {
                throw new IllegalStateException("Cart contains an invalid quantity");
            }

            Product product = productRepository.findById(entry.getKey())
                    .orElseThrow(() -> new ProductNotFoundException(entry.getKey()));
            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
            order.addItem(new OrderItem(product, quantity, product.getPrice()));
            totalAmount = totalAmount.add(lineTotal);
        }

        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);
        registerCartCleanupAfterCommit(sessionId);
        return toView(savedOrder);
    }

    private void registerCartCleanupAfterCommit(String sessionId) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                clearCartAfterCommit(sessionId);
            }
        });
    }

    private void clearCartAfterCommit(String sessionId) {
        RuntimeException lastFailure = null;
        for (int attempt = 1; attempt <= CART_CLEANUP_ATTEMPTS; attempt++) {
            try {
                cartRedisRepository.clear(sessionId);
                return;
            } catch (RuntimeException exception) {
                lastFailure = exception;
                log.warn("Cart cleanup attempt {}/{} failed for session {}",
                        attempt, CART_CLEANUP_ATTEMPTS, sessionId, exception);
            }
        }

        log.error("Order committed but cart cleanup failed after {} attempts for session {}",
                CART_CLEANUP_ATTEMPTS, sessionId, lastFailure);
    }

    private OrderView toView(Order order) {
        List<OrderLineView> lines = new ArrayList<>();
        for (OrderItem item : order.getItems()) {
            BigDecimal lineTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            lines.add(new OrderLineView(
                    item.getProduct().getId(),
                    item.getProduct().getName(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    lineTotal
            ));
        }
        return new OrderView(order.getId(), order.getOrderDate(), order.getTotalAmount(), List.copyOf(lines));
    }
}
