package com.shrnk.backend.analytics;

/**
 * Projection of one referer bucket for a link: the source and how many clicks
 * came from it. A missing referer is reported as {@code "direct"}.
 */
public interface RefererCount {

    String getReferer();

    long getClicks();
}
