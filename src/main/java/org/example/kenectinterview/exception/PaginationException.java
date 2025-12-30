package org.example.kenectinterview.exception;

public class PaginationException extends RuntimeException {
    public PaginationException(String message) {
        super(message);
    }

    public PaginationException(String message, Throwable cause) {
        super(message, cause);
    }
}
