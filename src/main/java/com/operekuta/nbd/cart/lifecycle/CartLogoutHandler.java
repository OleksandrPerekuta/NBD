package com.operekuta.nbd.cart.lifecycle;

import com.operekuta.nbd.cart.repository.CartRedisRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;

public class CartLogoutHandler implements LogoutHandler {

    private final CartRedisRepository cartRedisRepository;

    public CartLogoutHandler(CartRedisRepository cartRedisRepository) {
        this.cartRedisRepository = cartRedisRepository;
    }

    @Override
    public void logout(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) {
        String sessionId = request.getRequestedSessionId();
        if (request.getSession(false) != null) {
            sessionId = request.getSession(false).getId();
        }
        if (sessionId != null) {
            cartRedisRepository.clear(sessionId);
        }
    }
}
