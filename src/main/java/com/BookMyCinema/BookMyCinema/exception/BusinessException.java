package com.BookMyCinema.BookMyCinema.exception;

// Thrown when a request breaks a business rule, such as booking a seat that is already taken.
// The GlobalExceptionHandler turns this into a 409 (Conflict) response.
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}