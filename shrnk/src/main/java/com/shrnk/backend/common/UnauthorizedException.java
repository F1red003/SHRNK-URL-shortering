package com.shrnk.backend.common;

/**
 * Thrown for failed authentication (e.g. bad login credentials). Mapped to HTTP 401.
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
