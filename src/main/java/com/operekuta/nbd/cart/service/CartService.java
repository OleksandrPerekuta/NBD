package com.operekuta.nbd.cart.service;

import com.operekuta.nbd.cart.dto.CartItemView;
import com.operekuta.nbd.cart.dto.CartView;
import com.operekuta.nbd.cart.exception.CartItemNotFoundException;
import com.operekuta.nbd.cart.exception.InactiveSessionException;
import com.operekuta.nbd.cart.exception.InvalidQuantityException;
import com.operekuta.nbd.cart.repository.CartRedisRepository;
import com.operekuta.nbd.entity.Product;
import com.operekuta.nbd.product.exception.ProductNotFoundException;
import com.operekuta.nbd.repository.ProductRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class CartService {

    private final CartRedisRepository cartRedisRepository;
    private final ProductRepository productRepository;

    public CartService(CartRedisRepository cartRedisRepository, ProductRepository productRepository) {
        this.cartRedisRepository = cartRedisRepository;
        this.productRepository = productRepository;
    }

    public CartView getCart(HttpServletRequest request, Authentication authentication) {
        return buildCartView(requireActiveSessionId(request, authentication));
    }

    public CartView add(
            HttpServletRequest request,
            Authentication authentication,
            Long productId,
            Integer quantity
    ) {
        validateQuantity(quantity);
        String sessionId = requireActiveSessionId(request, authentication);
        requireProduct(productId);
        cartRedisRepository.addQuantity(sessionId, productId, quantity);
        return buildCartView(sessionId);
    }

    public CartView update(
            HttpServletRequest request,
            Authentication authentication,
            Long productId,
            Integer quantity
    ) {
        validateQuantity(quantity);
        String sessionId = requireActiveSessionId(request, authentication);
        requireProduct(productId);
        if (!cartRedisRepository.contains(sessionId, productId)) {
            throw new CartItemNotFoundException(productId);
        }
        cartRedisRepository.setQuantity(sessionId, productId, quantity);
        return buildCartView(sessionId);
    }

    public CartView remove(
            HttpServletRequest request,
            Authentication authentication,
            Long productId
    ) {
        String sessionId = requireActiveSessionId(request, authentication);
        cartRedisRepository.remove(sessionId, productId);
        return buildCartView(sessionId);
    }

    public void clear(HttpServletRequest request, Authentication authentication) {
        cartRedisRepository.clear(requireActiveSessionId(request, authentication));
    }

    private CartView buildCartView(String sessionId) {
        Map<Long, Integer> quantities = cartRedisRepository.findQuantities(sessionId);
        List<CartItemView> items = new ArrayList<>();

        quantities.forEach((productId, quantity) -> {
            Product product = requireProduct(productId);
            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
            items.add(new CartItemView(
                    product.getId(),
                    product.getName(),
                    product.getDescription(),
                    product.getPrice(),
                    quantity,
                    lineTotal
            ));
        });

        items.sort(Comparator.comparing(CartItemView::name));
        BigDecimal totalPrice = items.stream()
                .map(CartItemView::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartView(List.copyOf(items), totalPrice);
    }

    private Product requireProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
    }

    public String requireActiveSessionId(HttpServletRequest request, Authentication authentication) {
        boolean authenticated = authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
        HttpSession session = request.getSession(false);
        if (!authenticated || session == null) {
            throw new InactiveSessionException();
        }
        return session.getId();
    }

    private void validateQuantity(Integer quantity) {
        if (quantity == null || quantity < 1) {
            throw new InvalidQuantityException(quantity);
        }
    }
}
