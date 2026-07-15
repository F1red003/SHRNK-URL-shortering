package com.shrnk.backend.analytics;

import com.shrnk.backend.link.Link;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

/**
 * Unit tests for {@link ClickEventService} — the repository is mocked so we can
 * assert exactly what a recorded {@link ClickEvent} is built from.
 */
@ExtendWith(MockitoExtension.class)
class ClickEventServiceTest {

    @Mock
    private ClickEventRepository clickEventRepository;

    @InjectMocks
    private ClickEventService clickEventService;

    @Captor
    private ArgumentCaptor<ClickEvent> eventCaptor;

    @Test
    void recordBuildsClickEventFromLinkAndRequestMetadata() {
        Link link = new Link("abc1234", "https://example.com", null);
        Instant before = Instant.now();

        clickEventService.record(link, "https://twitter.com", "Mozilla/5.0");

        verify(clickEventRepository).save(eventCaptor.capture());
        ClickEvent saved = eventCaptor.getValue();
        assertThat(saved.getLink()).isSameAs(link);
        assertThat(saved.getReferer()).isEqualTo("https://twitter.com");
        assertThat(saved.getUserAgent()).isEqualTo("Mozilla/5.0");
        // Country is a placeholder for later geo-enrichment — always null for now.
        assertThat(saved.getCountry()).isNull();
        // Timestamp is stamped at record time.
        assertThat(saved.getClickedAt()).isBetween(before, Instant.now());
    }

    @Test
    void recordToleratesMissingRefererAndUserAgent() {
        Link link = new Link("abc1234", "https://example.com", null);

        clickEventService.record(link, null, null);

        verify(clickEventRepository).save(eventCaptor.capture());
        ClickEvent saved = eventCaptor.getValue();
        assertThat(saved.getLink()).isSameAs(link);
        assertThat(saved.getReferer()).isNull();
        assertThat(saved.getUserAgent()).isNull();
        assertThat(saved.getCountry()).isNull();
        assertThat(saved.getClickedAt()).isNotNull();
    }
}
