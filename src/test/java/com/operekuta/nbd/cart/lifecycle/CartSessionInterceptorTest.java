package com.operekuta.nbd.cart.lifecycle;

import com.operekuta.nbd.cart.repository.CartRedisRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CartSessionInterceptorTest {

    @Test
    void activeSessionRefreshesExistingCartTtl() {
        CartRedisRepository repository = mock(CartRedisRepository.class);
        CartSessionInterceptor interceptor = new CartSessionInterceptor(repository);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getId()).thenReturn("session-123");

        boolean handled = interceptor.preHandle(request, response, new Object());

        verify(repository).refreshTtlIfPresent("session-123");
        org.junit.jupiter.api.Assertions.assertTrue(handled);
    }

    @Test
    void requestWithoutSessionDoesNotTouchRedis() {
        CartRedisRepository repository = mock(CartRedisRepository.class);
        CartSessionInterceptor interceptor = new CartSessionInterceptor(repository);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        when(request.getSession(false)).thenReturn(null);

        boolean handled = interceptor.preHandle(request, response, new Object());

        verify(repository, never()).refreshTtlIfPresent("session-123");
        org.junit.jupiter.api.Assertions.assertTrue(handled);
    }
}
