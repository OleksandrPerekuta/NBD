package com.operekuta.nbd.exception;

import com.operekuta.nbd.auth.exception.DuplicateUsernameException;
import com.operekuta.nbd.cart.exception.CartItemNotFoundException;
import com.operekuta.nbd.cart.exception.InactiveSessionException;
import com.operekuta.nbd.cart.exception.InvalidQuantityException;
import com.operekuta.nbd.checkout.exception.EmptyCartException;
import com.operekuta.nbd.product.exception.ProductNotFoundException;
import com.operekuta.nbd.product.exception.CategoryNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;

import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(DuplicateUsernameException.class)
    public Object handleDuplicateUsername(
            DuplicateUsernameException exception,
            HttpServletRequest request
    ) {
        return renderError(request, HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler({
            ProductNotFoundException.class,
            CategoryNotFoundException.class,
            CartItemNotFoundException.class
    })
    public Object handleNotFound(RuntimeException exception, HttpServletRequest request) {
        return renderError(request, HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(InactiveSessionException.class)
    public Object handleUnauthorized(RuntimeException exception, HttpServletRequest request) {
        return renderError(request, HttpStatus.UNAUTHORIZED, exception.getMessage());
    }

    @ExceptionHandler({
            InvalidQuantityException.class,
            EmptyCartException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    public Object handleBadRequest(Exception exception, HttpServletRequest request) {
        String message = exception.getMessage() == null
                ? "The request is invalid"
                : exception.getMessage();
        return renderError(request, HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {
        return renderError(request, HttpStatus.BAD_REQUEST, validationMessage(exception.getBindingResult()));
    }

    @ExceptionHandler(BindException.class)
    public Object handleBindException(BindException exception, HttpServletRequest request) {
        return renderError(request, HttpStatus.BAD_REQUEST, validationMessage(exception.getBindingResult()));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public Object handleConstraintViolation(
            ConstraintViolationException exception,
            HttpServletRequest request
    ) {
        String message = exception.getConstraintViolations().stream()
                .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                .collect(Collectors.joining("; "));
        return renderError(request, HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(Exception.class)
    public Object handleUnexpected(Exception exception, HttpServletRequest request) {
        log.error("Unhandled application error for {} {}", request.getMethod(), request.getRequestURI(), exception);
        return renderError(request, HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
    }

    private String validationMessage(org.springframework.validation.BindingResult bindingResult) {
        String message = bindingResult.getFieldErrors().stream()
                .map(this::fieldErrorMessage)
                .collect(Collectors.joining("; "));
        return message.isBlank() ? "Request validation failed" : message;
    }

    private String fieldErrorMessage(FieldError error) {
        return error.getField() + ": " + error.getDefaultMessage();
    }

    private Object renderError(HttpServletRequest request, HttpStatus status, String message) {
        if (isHtmlRequest(request)) {
            ModelAndView modelAndView = new ModelAndView("error");
            modelAndView.setStatus(status);
            modelAndView.addObject("status", status.value());
            modelAndView.addObject("message", message);
            return modelAndView;
        }

        return ResponseEntity.status(status)
                .body(new ErrorResponse(status.value(), status.getReasonPhrase(), message));
    }

    private boolean isHtmlRequest(HttpServletRequest request) {
        String accept = request.getHeader("Accept");
        return accept != null && accept.contains("text/html");
    }

    public record ErrorResponse(int status, String error, String message) {
    }
}
