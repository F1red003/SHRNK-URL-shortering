package com.shrnk.backend.analytics;

/**
 * Projection of a link's total aggregated clicks, used to attach counts to a
 * batch of links in a single query.
 */
public interface LinkClickTotal {

    Long getLinkId();

    long getTotal();
}
