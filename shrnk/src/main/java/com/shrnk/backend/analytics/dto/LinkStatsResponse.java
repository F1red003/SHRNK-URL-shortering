package com.shrnk.backend.analytics.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * Analytics for a single link: headline total, the daily time-series for
 * charting, and the top referers.
 *
 * @param linkId      the link's id
 * @param shortCode   the link's short code
 * @param originalUrl the target URL
 * @param totalClicks total aggregated clicks across all days
 * @param series      daily click counts, oldest first
 * @param topReferers busiest referers first ({@code "direct"} for none)
 */
public record LinkStatsResponse(
        Long linkId,
        String shortCode,
        String originalUrl,
        long totalClicks,
        List<DailyClicks> series,
        List<RefererCount> topReferers) {

    /** One point in the click time-series. */
    public record DailyClicks(LocalDate date, long clicks) {
    }

    /** One referer bucket. */
    public record RefererCount(String referer, long clicks) {
    }
}
