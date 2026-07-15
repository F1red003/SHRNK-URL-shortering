package com.shrnk.backend.analytics;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Drives the analytics rollup on a fixed schedule. The interval and initial
 * delay come from configuration (backed by {@code ANALYTICS_AGGREGATION_*} env
 * vars), so the cadence is tunable per environment without a code change.
 *
 * <p>{@code fixedDelay} (not {@code fixedRate}) means the next run starts only
 * after the previous one finishes, so a slow rollup never overlaps itself.
 */
@Component
public class AnalyticsAggregationScheduler {

    private static final Logger log = LoggerFactory.getLogger(AnalyticsAggregationScheduler.class);

    private final AnalyticsAggregationService aggregationService;

    public AnalyticsAggregationScheduler(AnalyticsAggregationService aggregationService) {
        this.aggregationService = aggregationService;
    }

    @Scheduled(
            fixedDelayString = "${analytics.aggregation.interval-ms}",
            initialDelayString = "${analytics.aggregation.initial-delay-ms}")
    public void aggregate() {
        long start = System.currentTimeMillis();
        try {
            int rows = aggregationService.aggregate();
            log.debug("Analytics rollup wrote {} click_stat row(s) in {} ms",
                    rows, System.currentTimeMillis() - start);
        } catch (Exception e) {
            // Swallow so a transient failure doesn't kill the scheduler thread;
            // the next tick simply retries (the rollup is idempotent).
            log.warn("Analytics rollup failed; will retry on next tick", e);
        }
    }
}
