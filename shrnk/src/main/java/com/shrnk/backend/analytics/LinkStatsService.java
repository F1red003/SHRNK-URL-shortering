package com.shrnk.backend.analytics;

import com.shrnk.backend.analytics.dto.LinkStatsResponse;
import com.shrnk.backend.common.NotFoundException;
import com.shrnk.backend.link.Link;
import com.shrnk.backend.link.LinkRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The analytics read side: serves totals and per-link stats out of the
 * {@link ClickStat} summary that the worker maintains, plus top referers from
 * the raw {@link ClickEvent} log. Every read is scoped to the owning user.
 */
@Service
public class LinkStatsService {

    /** How many referer buckets to surface per link. */
    private static final int TOP_REFERERS_LIMIT = 10;

    private final LinkRepository linkRepository;
    private final ClickStatRepository clickStatRepository;
    private final ClickEventRepository clickEventRepository;

    public LinkStatsService(LinkRepository linkRepository,
                            ClickStatRepository clickStatRepository,
                            ClickEventRepository clickEventRepository) {
        this.linkRepository = linkRepository;
        this.clickStatRepository = clickStatRepository;
        this.clickEventRepository = clickEventRepository;
    }

    /**
     * Total aggregated clicks per link id, for the given links, in one query.
     * Links with no clicks yet are simply absent from the map (callers default
     * to {@code 0}).
     */
    @Transactional(readOnly = true)
    public Map<Long, Long> totalClicksByLink(Collection<Long> linkIds) {
        if (linkIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, Long> totals = new HashMap<>();
        for (LinkClickTotal row : clickStatRepository.totalsForLinks(linkIds)) {
            totals.put(row.getLinkId(), row.getTotal());
        }
        return totals;
    }

    /**
     * Full analytics for one link the caller owns.
     *
     * @throws NotFoundException if the link doesn't exist or isn't owned by the caller
     *         (same response either way, so ownership isn't leaked)
     */
    @Transactional(readOnly = true)
    public LinkStatsResponse statsFor(Long linkId, Long ownerId) {
        Link link = linkRepository.findByIdAndUser_Id(linkId, ownerId)
                .orElseThrow(() -> new NotFoundException("No link found with id " + linkId));

        List<LinkStatsResponse.DailyClicks> series = clickStatRepository
                .findByLink_IdOrderByStatDateAsc(linkId).stream()
                .map(stat -> new LinkStatsResponse.DailyClicks(stat.getStatDate(), stat.getClickCount()))
                .toList();

        long totalClicks = series.stream().mapToLong(LinkStatsResponse.DailyClicks::clicks).sum();

        List<LinkStatsResponse.RefererCount> topReferers = clickEventRepository
                .topReferers(linkId, PageRequest.of(0, TOP_REFERERS_LIMIT)).stream()
                .map(r -> new LinkStatsResponse.RefererCount(r.getReferer(), r.getClicks()))
                .toList();

        return new LinkStatsResponse(
                link.getId(),
                link.getShortCode(),
                link.getOriginalUrl(),
                totalClicks,
                series,
                topReferers);
    }
}
