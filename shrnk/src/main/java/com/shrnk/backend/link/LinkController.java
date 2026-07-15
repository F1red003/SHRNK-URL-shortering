package com.shrnk.backend.link;

import com.shrnk.backend.analytics.LinkStatsService;
import com.shrnk.backend.config.AuthenticatedUser;
import com.shrnk.backend.config.ShrnkProperties;
import com.shrnk.backend.link.dto.CreateLinkRequest;
import com.shrnk.backend.link.dto.CreateLinkResponse;
import com.shrnk.backend.link.dto.LinkResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Authenticated link management. All endpoints here require a valid token and
 * operate only on the caller's own links.
 */
@RestController
@RequestMapping("/api/links")
public class LinkController {

    private final LinkService linkService;
    private final LinkStatsService linkStatsService;
    private final ShrnkProperties properties;

    public LinkController(LinkService linkService, LinkStatsService linkStatsService,
                          ShrnkProperties properties) {
        this.linkService = linkService;
        this.linkStatsService = linkStatsService;
        this.properties = properties;
    }

    @PostMapping
    public ResponseEntity<CreateLinkResponse> create(@Valid @RequestBody CreateLinkRequest request,
                                                     @AuthenticationPrincipal AuthenticatedUser principal) {
        Link link = linkService.create(request.url(), principal.id());
        CreateLinkResponse body = new CreateLinkResponse(
                link.getShortCode(),
                buildShortUrl(link.getShortCode()),
                link.getOriginalUrl()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @GetMapping
    public List<LinkResponse> list(@AuthenticationPrincipal AuthenticatedUser principal) {
        List<Link> links = linkService.listForUser(principal.id());
        Map<Long, Long> totals = linkStatsService.totalClicksByLink(
                links.stream().map(Link::getId).toList());
        return links.stream()
                .map(link -> new LinkResponse(
                        link.getId(),
                        link.getShortCode(),
                        buildShortUrl(link.getShortCode()),
                        link.getOriginalUrl(),
                        totals.getOrDefault(link.getId(), 0L),
                        link.getCreatedAt()))
                .toList();
    }

    private String buildShortUrl(String code) {
        String base = properties.baseUrl();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base + "/" + code;
    }
}
