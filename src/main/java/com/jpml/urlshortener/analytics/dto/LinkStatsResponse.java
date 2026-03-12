package com.jpml.urlshortener.analytics.dto;

import java.time.LocalDate;
import java.util.List;

public record LinkStatsResponse(
        long linkId,
        String code,
        long totalClicks,
        List<DailyClicks> last30Days
) {
    public record DailyClicks(LocalDate day, long clicks) {}
}


