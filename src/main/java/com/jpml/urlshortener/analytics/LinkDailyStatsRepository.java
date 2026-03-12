package com.jpml.urlshortener.analytics;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LinkDailyStatsRepository extends JpaRepository<LinkDailyStats, LinkDailyStatsId> {
    List<LinkDailyStats> findTop30ByIdLinkIdOrderByIdDayDesc(long linkId);
}


