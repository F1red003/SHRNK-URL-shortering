package com.shrnk.backend.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * JWT settings, bound from the {@code jwt.*} namespace.
 *
 * <p>{@code secret} has no configured fallback — it must come from {@code JWT_SECRET}.
 * The validation below makes a missing or too-short secret fail fast at startup
 * with a clear message (rather than a cryptic key error later): HS256 requires a
 * key of at least 32 bytes. If {@code JWT_SECRET} is unset the binder leaves the
 * literal placeholder, which trips {@code @Size} and surfaces this message.
 *
 * @param secret     HMAC signing secret (from {@code JWT_SECRET}); at least 32 bytes
 * @param expiration how long an issued token stays valid
 */
@ConfigurationProperties(prefix = "jwt")
@Validated
public record JwtProperties(
        @NotBlank(message = "JWT_SECRET must be set")
        @Size(min = 32, message = "JWT_SECRET must be at least 32 bytes (HS256); set the JWT_SECRET env var")
        String secret,
        Duration expiration) {
}
