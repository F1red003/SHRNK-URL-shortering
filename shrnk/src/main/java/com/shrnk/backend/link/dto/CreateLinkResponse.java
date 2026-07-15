package com.shrnk.backend.link.dto;

/**
 * Response returned after creating a short link.
 *
 * @param shortCode   the generated code
 * @param shortUrl    the full short URL (base URL + code)
 * @param originalUrl the original target URL
 */
public record CreateLinkResponse(String shortCode, String shortUrl, String originalUrl) {
}
