package com.operekuta.nbd.cart.lifecycle;

import com.operekuta.nbd.cart.repository.CartRedisRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class CartSessionInterceptor implements HandlerInterceptor {

    private final CartRedisRepository cartRedisRepository;

    public CartSessionInterceptor(CartRedisRepository cartRedisRepository) {
        this.cartRedisRepository = cartRedisRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response, Object handler) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            cartRedisRepository.refreshTtlIfPresent(session.getId());
        }
        return true;
    }
}
