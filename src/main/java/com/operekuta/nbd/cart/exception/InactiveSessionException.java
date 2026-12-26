package com.operekuta.nbd.cart.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class InactiveSessionException extends RuntimeException {

    public InactiveSessionException() {
        super("An active authenticated session is required");
    }
}
