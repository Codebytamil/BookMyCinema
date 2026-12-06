package com.BookMyCinema.BookMyCinema.exception;

// Thrown when a requested item (user, show, seat) does not exist.
// The GlobalExceptionHandler turns this into a 404 response.
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}