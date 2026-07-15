package com.shrnk.backend.user.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Login payload.
 *
 * @param email    the user's email
 * @param password plaintext password to verify
 */
public record LoginRequest(
        @NotBlank(message = "email is required") String email,
        @NotBlank(message = "password is required") String password
) {
}
