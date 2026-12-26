package com.operekuta.nbd.session.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/session")
public class SessionController {

    @GetMapping("/status")
    public ResponseEntity<SessionStatusResponse> status(
            HttpServletRequest request,
            Authentication authentication
    ) {
        HttpSession session = request.getSession(false);
        boolean active = session != null
                && authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);

        SessionStatusResponse response = new SessionStatusResponse(active);
        return ResponseEntity.status(active ? HttpStatus.OK : HttpStatus.UNAUTHORIZED)
                .body(response);
    }

    public record SessionStatusResponse(boolean active) {
    }
}
