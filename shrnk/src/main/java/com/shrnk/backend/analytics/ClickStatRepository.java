package com.shrnk.backend.analytics;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ClickStatRepository extends JpaRepository<ClickStat, Long> {

    /** Daily aggregate rows for one link, oldest first — the charting time-series. */
    List<ClickStat> findByLink_IdOrderByStatDateAsc(Long linkId);

    /** Total clicks for one link, summed over its daily aggregates ({@code 0} if none). */
    @Query("select coalesce(sum(cs.clickCount), 0) from ClickStat cs where cs.link.id = :linkId")
    long totalClicksForLink(@Param("linkId") Long linkId);

    /** Totals for a batch of links, so a listing needs one query rather than N. */
    @Query("""
            select cs.link.id as linkId, coalesce(sum(cs.clickCount), 0) as total
            from ClickStat cs
            where cs.link.id in :linkIds
            group by cs.link.id
            """)
    List<LinkClickTotal> totalsForLinks(@Param("linkIds") Collection<Long> linkIds);

    /**
     * Rolls the raw {@code click_event} rows up into the {@code click_stat}
     * daily summary in a single set-based statement: one row per (link, day)
     * with the click count. The upsert makes the whole operation idempotent —
     * re-running simply recomputes each day's count, so a crashed or repeated
     * run is self-healing rather than double-counting.
     *
     * @return number of {@code click_stat} rows inserted or updated
     */
    @Modifying
    @Query(value = """
            INSERT INTO click_stat (link_id, stat_date, click_count)
            SELECT link_id, DATE(clicked_at), COUNT(*)
            FROM click_event
            GROUP BY link_id, DATE(clicked_at)
            ON DUPLICATE KEY UPDATE click_count = VALUES(click_count)
            """, nativeQuery = true)
    int aggregateDailyClicks();
}
