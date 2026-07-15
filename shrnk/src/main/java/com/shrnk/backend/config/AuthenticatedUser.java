package com.shrnk.backend.config;

/**
 * The security principal placed in the {@code SecurityContext} for an
 * authenticated request. Carries just enough identity to scope resources to
 * the caller without another DB lookup.
 *
 * @param id    the user's database id
 * @param email the user's email
 */
public record AuthenticatedUser(Long id, String email) {
}
