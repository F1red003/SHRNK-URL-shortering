package com.shrnk.backend.analytics;

import com.shrnk.backend.link.Link;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * A daily aggregate of clicks for a {@link Link}: one row per (link, day),
 * maintained by the analytics worker from raw {@link ClickEvent} rows.
 */
@Entity
@Table(
        name = "click_stat",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_click_stat_link_date",
                columnNames = {"link_id", "stat_date"}
        )
)
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ClickStat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "link_id", nullable = false, foreignKey = @ForeignKey(name = "fk_click_stat_link"))
    private Link link;

    @Column(name = "stat_date", nullable = false)
    private LocalDate statDate;

    @Column(name = "click_count", nullable = false)
    private long clickCount;

    public ClickStat(Link link, LocalDate statDate, long clickCount) {
        this.link = link;
        this.statDate = statDate;
        this.clickCount = clickCount;
    }
}
