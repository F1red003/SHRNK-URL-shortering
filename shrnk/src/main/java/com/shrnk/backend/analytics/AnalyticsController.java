package com.shrnk.backend.analytics;

import com.shrnk.backend.analytics.dto.LinkStatsResponse;
import com.shrnk.backend.config.AuthenticatedUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Authenticated analytics reads for a single link. Lives under
 * {@code /api/links/**}, so Spring Security already requires a token; ownership
 * is enforced in the service (unknown or foreign links yield 404).
 */
@RestController
@RequestMapping("/api/links")
public class AnalyticsController {

    private final LinkStatsService linkStatsService;

    public AnalyticsController(LinkStatsService linkStatsService) {
        this.linkStatsService = linkStatsService;
    }

    @GetMapping("/{id}/stats")
    public LinkStatsResponse stats(@PathVariable Long id,
                                   @AuthenticationPrincipal AuthenticatedUser principal) {
        return linkStatsService.statsFor(id, principal.id());
    }
}
