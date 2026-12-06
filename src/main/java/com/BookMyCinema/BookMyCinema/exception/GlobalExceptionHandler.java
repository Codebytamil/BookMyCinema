package com.BookMyCinema.BookMyCinema.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Collectors;

// @RestControllerAdvice = one place that catches errors from ALL controllers.
// Without it, each controller would need its own try/catch blocks.
@RestControllerAdvice
public class GlobalExceptionHandler {

    // The logger prints messages to the console and to Render's log viewer.
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Item not found -> 404
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex, HttpServletRequest req) {
        log.warn("Not found: {} [{}]", ex.getMessage(), req.getRequestURI());
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), req);
    }

    // Business rule broken (e.g. seat already booked) -> 409
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException ex, HttpServletRequest req) {
        log.warn("Business rule failed: {} [{}]", ex.getMessage(), req.getRequestURI());
        return build(HttpStatus.CONFLICT, ex.getMessage(), req);
    }

    // @Valid failed (e.g. empty name, bad email) -> 400, with each field's problem listed
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining("; "));
        log.warn("Validation failed: {} [{}]", message, req.getRequestURI());
        return build(HttpStatus.BAD_REQUEST, message, req);
    }

    // Broken JSON, missing URL parameter, or wrong parameter type -> 400
    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ErrorResponse> handleBadRequest(Exception ex, HttpServletRequest req) {
        log.warn("Bad request: {} [{}]", ex.getMessage(), req.getRequestURI());
        return build(HttpStatus.BAD_REQUEST, "Invalid request. Check the JSON body or URL parameters.", req);
    }

    // Wrong URL -> 404
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoRoute(NoResourceFoundException ex, HttpServletRequest req) {
        log.warn("No route for {}", req.getRequestURI());
        return build(HttpStatus.NOT_FOUND, "No API endpoint at this address", req);
    }

    // Wrong HTTP method, e.g. GET on a POST-only URL -> 405
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethod(HttpRequestMethodNotSupportedException ex, HttpServletRequest req) {
        log.warn("Method {} not allowed on {}", ex.getMethod(), req.getRequestURI());
        return build(HttpStatus.METHOD_NOT_ALLOWED, "This HTTP method is not allowed for this address", req);
    }

    // Anything else we didn't expect -> 500.
    // The full stack trace goes to the logs, but the user only sees a safe message.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, HttpServletRequest req) {
        log.error("Unexpected error on {}", req.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong. Please try again.", req);
    }

    // Small helper so every error has the same shape
    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message, HttpServletRequest req) {
        ErrorResponse body = new ErrorResponse(status.value(), status.getReasonPhrase(), message, req.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }
}