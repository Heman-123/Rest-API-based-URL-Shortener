package com.jpml.urlshortener.analytics;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "link_daily_stats")
public class LinkDailyStats {
    @EmbeddedId
    private LinkDailyStatsId id;

    @Column(name = "clicks", nullable = false)
    private long clicks;
}


