package com.shrnk.backend.analytics;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The analytics worker's write side: rolls raw {@link ClickEvent} rows up into
 * the {@link ClickStat} daily summary. The rollup is a single idempotent
 * set-based upsert, so it is safe to run on any schedule and self-heals after a
 * missed or repeated run.
 */
@Service
public class AnalyticsAggregationService {

    private final ClickStatRepository clickStatRepository;

    public AnalyticsAggregationService(ClickStatRepository clickStatRepository) {
        this.clickStatRepository = clickStatRepository;
    }

    /**
     * Recomputes the daily click aggregates from the raw event log.
     *
     * @return number of {@code click_stat} rows written (inserted or updated)
     */
    @Transactional
    public int aggregate() {
        return clickStatRepository.aggregateDailyClicks();
    }
}
