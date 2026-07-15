package com.shrnk.backend.link.dto;

import java.time.Instant;

/**
 * A link as returned in listings, including its total aggregated click count.
 *
 * @param id          the link's id (used for the stats endpoint)
 * @param shortCode   the code
 * @param shortUrl    the full short URL
 * @param originalUrl the target URL
 * @param totalClicks total clicks so far, per the latest analytics rollup
 * @param createdAt   when the link was created
 */
public record LinkResponse(Long id, String shortCode, String shortUrl, String originalUrl,
                           long totalClicks, Instant createdAt) {
}
