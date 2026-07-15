package com.shrnk.backend.analytics;

import com.shrnk.backend.link.Link;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Records raw click events. Country is left {@code null} for now — a placeholder
 * for later geo-enrichment.
 */
@Service
public class ClickEventService {

    private final ClickEventRepository clickEventRepository;

    public ClickEventService(ClickEventRepository clickEventRepository) {
        this.clickEventRepository = clickEventRepository;
    }

    @Transactional
    public void record(Link link, String referer, String userAgent) {
        ClickEvent event = new ClickEvent(link, Instant.now(), referer, userAgent, null);
        clickEventRepository.save(event);
    }
}
