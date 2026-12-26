package com.operekuta.nbd.cart.service;

import com.operekuta.nbd.cart.exception.CartItemNotFoundException;
import com.operekuta.nbd.cart.exception.InactiveSessionException;
import com.operekuta.nbd.cart.exception.InvalidQuantityException;
import com.operekuta.nbd.cart.repository.CartRedisRepository;
import com.operekuta.nbd.entity.Product;
import com.operekuta.nbd.repository.ProductRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    private static final String SESSION_ID = "session-123";

    @Mock
    private CartRedisRepository cartRedisRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpSession session;

    @Mock
    private Authentication authentication;

    private CartService cartService;
    private Product product;

    @BeforeEach
    void setUp() {
        cartService = new CartService(cartRedisRepository, productRepository);
        product = new Product("Keyboard", "electronics", "Mechanical keyboard", new BigDecimal("49.99"));
        product.setId(42L);
    }

    @Test
    void addRequiresAnActiveSessionAndPersistsQuantity() {
        stubAuthenticatedSession();
        when(productRepository.findById(42L)).thenReturn(Optional.of(product));
        when(cartRedisRepository.findQuantities(SESSION_ID)).thenReturn(Map.of(42L, 2));

        var cart = cartService.add(request, authentication, 42L, 2);

        verify(cartRedisRepository).addQuantity(SESSION_ID, 42L, 2);
        assertEquals(1, cart.items().size());
        assertEquals(new BigDecimal("99.98"), cart.totalPrice());
    }

    @Test
    void updateRejectsProductThatIsNotAlreadyInCart() {
        stubAuthenticatedSession();
        when(productRepository.findById(42L)).thenReturn(Optional.of(product));
        when(cartRedisRepository.contains(SESSION_ID, 42L)).thenReturn(false);

        assertThrows(
                CartItemNotFoundException.class,
                () -> cartService.update(request, authentication, 42L, 3)
        );

        verify(cartRedisRepository, never()).setQuantity(SESSION_ID, 42L, 3);
    }

    @Test
    void addRejectsNonPositiveQuantity() {
        assertThrows(
                InvalidQuantityException.class,
                () -> cartService.add(request, authentication, 42L, 0)
        );

        verify(productRepository, never()).findById(42L);
    }

    @Test
    void cartOperationsRejectMissingSession() {
        when(request.getSession(false)).thenReturn(null);

        assertThrows(
                InactiveSessionException.class,
                () -> cartService.getCart(request, authentication)
        );

        verify(cartRedisRepository, never()).findQuantities(SESSION_ID);
    }

    @Test
    void cartOperationsRejectAnonymousAuthentication() {
        stubSession();
        Authentication anonymous = new AnonymousAuthenticationToken(
                "anonymous-key",
                "anonymousUser",
                List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS"))
        );

        assertThrows(
                InactiveSessionException.class,
                () -> cartService.getCart(request, anonymous)
        );

        verify(cartRedisRepository, never()).findQuantities(SESSION_ID);
    }

    private void stubAuthenticatedSession() {
        stubSession();
        when(session.getId()).thenReturn(SESSION_ID);
        when(authentication.isAuthenticated()).thenReturn(true);
    }

    private void stubSession() {
        when(request.getSession(false)).thenReturn(session);
    }
}
