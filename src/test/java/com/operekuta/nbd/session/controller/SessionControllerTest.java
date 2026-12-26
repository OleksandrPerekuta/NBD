package com.operekuta.nbd.session.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SessionControllerTest {

    private final SessionController controller = new SessionController();

    @Test
    void statusReturnsOkForAuthenticatedSession() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpSession session = mock(HttpSession.class);
        Authentication authentication = mock(Authentication.class);
        when(request.getSession(false)).thenReturn(session);
        when(authentication.isAuthenticated()).thenReturn(true);

        ResponseEntity<SessionController.SessionStatusResponse> response =
                controller.status(request, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(true, response.getBody().active());
    }

    @Test
    void statusReturnsUnauthorizedWhenSessionIsMissing() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        Authentication authentication = mock(Authentication.class);
        when(request.getSession(false)).thenReturn(null);
        when(authentication.isAuthenticated()).thenReturn(true);

        ResponseEntity<SessionController.SessionStatusResponse> response =
                controller.status(request, authentication);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals(false, response.getBody().active());
    }
}
