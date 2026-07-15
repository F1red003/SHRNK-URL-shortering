package com.shrnk.backend.analytics;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClickEventRepository extends JpaRepository<ClickEvent, Long> {

    /**
     * Top referers for a link, busiest first. Referers are not rolled into the
     * daily {@code click_stat} table, so this reads the raw events directly; a
     * missing referer is bucketed as {@code "direct"}. Use {@link Pageable} to
     * cap the result to the top N.
     */
    @Query("""
            select coalesce(ce.referer, 'direct') as referer, count(ce) as clicks
            from ClickEvent ce
            where ce.link.id = :linkId
            group by ce.referer
            order by count(ce) desc
            """)
    List<RefererCount> topReferers(@Param("linkId") Long linkId, Pageable pageable);
}
