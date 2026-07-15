package com.shrnk.backend.analytics;

import com.shrnk.backend.link.Link;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

/**
 * A single raw click on a {@link Link}. These rows are the source data the
 * analytics worker rolls up into {@link ClickStat}. {@code country} is a
 * placeholder for later geo-enrichment.
 */
@Entity
@Table(
        name = "click_event",
        indexes = @Index(name = "idx_click_event_link_id", columnList = "link_id")
)
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ClickEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "link_id", nullable = false, foreignKey = @ForeignKey(name = "fk_click_event_link"))
    private Link link;

    @JdbcTypeCode(SqlTypes.TIMESTAMP)
    @Column(name = "clicked_at", nullable = false)
    private Instant clickedAt;

    @Column(length = 512)
    private String referer;

    @Column(name = "user_agent", length = 512)
    private String userAgent;

    @Column(length = 64)
    private String country;

    public ClickEvent(Link link, Instant clickedAt, String referer, String userAgent, String country) {
        this.link = link;
        this.clickedAt = clickedAt;
        this.referer = referer;
        this.userAgent = userAgent;
        this.country = country;
    }
}
