package com.shrnk.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Application-level settings, bound from the {@code app.*} configuration namespace.
 *
 * @param baseUrl    public origin used to build full short URLs (from {@code APP_BASE_URL})
 * @param codeLength number of base62 characters in a generated short code
 */
@ConfigurationProperties(prefix = "app")
public record ShrnkProperties(String baseUrl, int codeLength) {
}
