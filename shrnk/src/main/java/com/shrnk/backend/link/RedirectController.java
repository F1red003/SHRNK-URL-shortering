package com.shrnk.backend.link;

import com.shrnk.backend.analytics.ClickEventService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * Public redirect endpoint. Resolves a short code, records the click, and
 * issues a 302 to the original URL. Unknown codes yield a 404 (via the global
 * exception handler).
 */
@RestController
public class RedirectController {

    private final LinkService linkService;
    private final ClickEventService clickEventService;

    public RedirectController(LinkService linkService, ClickEventService clickEventService) {
        this.linkService = linkService;
        this.clickEventService = clickEventService;
    }

    @GetMapping("/{code}")
    public ResponseEntity<Void> redirect(@PathVariable String code, HttpServletRequest request) {
        Link link = linkService.resolve(code);
        clickEventService.record(link, request.getHeader("Referer"), request.getHeader("User-Agent"));
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(link.getOriginalUrl()))
                .build();
    }
}
