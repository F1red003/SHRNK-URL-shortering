package com.shrnk.backend.link.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

/**
 * Request body for creating a short link.
 *
 * @param url the original URL to shorten (must be a valid http/https URL)
 */
public record CreateLinkRequest(
        @NotBlank(message = "url is required")
        @Size(max = 2048, message = "url must be at most 2048 characters")
        @URL(message = "url must be a valid URL")
        @Pattern(regexp = "^https?://.+", message = "url must start with http:// or https://")
        String url
) {
}
