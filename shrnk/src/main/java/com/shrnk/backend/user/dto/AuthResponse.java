package com.shrnk.backend.user.dto;

/**
 * Response returned by register/login.
 *
 * @param token     the signed JWT
 * @param tokenType always {@code "Bearer"}
 * @param email     the authenticated user's email
 */
public record AuthResponse(String token, String tokenType, String email) {

    public static AuthResponse bearer(String token, String email) {
        return new AuthResponse(token, "Bearer", email);
    }
}
